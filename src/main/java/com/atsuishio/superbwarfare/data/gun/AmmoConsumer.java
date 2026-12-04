package com.atsuishio.superbwarfare.data.gun;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.annotation.ServerOnly;
import com.atsuishio.superbwarfare.data.DeserializeFromString;
import com.atsuishio.superbwarfare.data.JsonPropertyModifier;
import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.Prop;
import com.atsuishio.superbwarfare.data.PropertyModifier;
import com.atsuishio.superbwarfare.data.STOFactory;
import com.atsuishio.superbwarfare.data.StringInstanceBuilder;
import com.atsuishio.superbwarfare.data.StringToObject;
import com.atsuishio.superbwarfare.serialization.kserializer.GsonObjectSerializer;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Locale;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmClassMappingKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.Transient;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@STOFactory(factory = AmmoConsumer.AmmoConsumerInstanceBuilder.class)
@Serializable
public final class AmmoConsumer implements DeserializeFromString, PropertyModifier<GunData, DefaultGunData> {
   @NotNull
   public static final AmmoConsumer.Companion Companion = new AmmoConsumer.Companion(null);
   @SerializedName("Ammo")
   @Nullable
   private String ammo;
   @SerializedName("ConsumptionItem")
   @Nullable
   private String consumptionItem;
   @SerializedName("AmmoSlot")
   @NotNull
   private String ammoSlot = "Default";
   @ServerOnly
   @SerializedName("Projectile")
   @Nullable
   private StringToObject<ProjectileInfo> projectile;
   @SerializedName("Override")
   @Nullable
   private JsonObject override;
   @SerializedName("Icon")
   @NotNull
   private String icon;
   @SerializedName("ShouldUnload")
   private boolean shouldUnload;
   @NotNull
   private transient AmmoConsumer.AmmoConsumeType type;
   private transient int loadAmount;
   private transient boolean initialized;
   @Nullable
   private transient Ammo playerAmmoType;
   @NotNull
   private transient ItemStack stack;
   @NotNull
   private final transient JsonPropertyModifier<GunData, DefaultGunData> jsonPropModifier;
   @NotNull
   private final transient JsonPropertyModifier<GunData, DefaultGunData> projectileBeltJsonPropModifier;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;
   @NotNull
   private static final AmmoConsumer INVALID = new AmmoConsumer();
   @NotNull
   private static final Set<String> PROJECTILE_BELT_PROPERTY_NAMES;
   @NotNull
   private static final Pattern AMMO_PATTERN;

   public AmmoConsumer() {
      String var10001 = Mod.Companion.loc("textures/overlay/vehicle/weapon/icons/empty.png").toString();
      Intrinsics.checkNotNullExpressionValue(var10001, "toString(...)");
      this.icon = var10001;
      this.shouldUnload = true;
      this.type = AmmoConsumer.AmmoConsumeType.EMPTY;
      this.loadAmount = 1;
      ItemStack var1 = ItemStack.EMPTY;
      Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
      this.stack = var1;
      this.jsonPropModifier = new JsonPropertyModifier<>(GunProp.Companion.getEntries());
      this.projectileBeltJsonPropModifier = new JsonPropertyModifier<>(GunProp.Companion.getEntries());
   }

   @Nullable
   public final String getAmmo() {
      return this.ammo;
   }

   public final void setAmmo(@Nullable String var1) {
      this.ammo = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Ammo")
   public static void getAmmo$annotations() {
   }

   @Nullable
   public final String getConsumptionItem() {
      return this.consumptionItem;
   }

   public final void setConsumptionItem(@Nullable String var1) {
      this.consumptionItem = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ConsumptionItem")
   public static void getConsumptionItem$annotations() {
   }

   @NotNull
   public final String getAmmoSlot() {
      return this.ammoSlot;
   }

   public final void setAmmoSlot(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.ammoSlot = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AmmoSlot")
   public static void getAmmoSlot$annotations() {
   }

   @Nullable
   public final StringToObject<ProjectileInfo> getProjectile() {
      return this.projectile;
   }

   public final void setProjectile(@Nullable StringToObject<ProjectileInfo> var1) {
      this.projectile = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Projectile")
   public static void getProjectile$annotations() {
   }

   @Nullable
   public final JsonObject getOverride() {
      return this.override;
   }

   public final void setOverride(@Nullable JsonObject var1) {
      this.override = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Override")
   public static void getOverride$annotations() {
   }

   @NotNull
   public final String getIcon() {
      return this.icon;
   }

   public final void setIcon(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.icon = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Icon")
   public static void getIcon$annotations() {
   }

   public final boolean getShouldUnload() {
      return this.shouldUnload;
   }

   public final void setShouldUnload(boolean var1) {
      this.shouldUnload = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ShouldUnload")
   public static void getShouldUnload$annotations() {
   }

   @NotNull
   public final AmmoConsumer.AmmoConsumeType getType() {
      return this.type;
   }

   public final void setType(@NotNull AmmoConsumer.AmmoConsumeType var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.type = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getType$annotations() {
   }

   public final int getLoadAmount() {
      return this.loadAmount;
   }

   public final void setLoadAmount(int var1) {
      this.loadAmount = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getLoadAmount$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getInitialized$annotations() {
   }

   @Nullable
   public final Ammo getPlayerAmmoType() {
      return this.playerAmmoType;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getPlayerAmmoType$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getStack$annotations() {
   }

   @NotNull
   public final ItemStack stack() {
      return this.stack;
   }

   public final boolean initialized() {
      return this.initialized;
   }

   public final boolean isAmmoItem(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      return MinecraftUtil.isSameItemStack(stack, this.stack);
   }

   public final int consume(@NotNull GunData data, @NotNull Entity shooter, int count) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(shooter, "shooter");
      IntRef countx = new IntRef();
      countx.element = count;
      if (!this.initialized) {
         this.init();
      }

      if (countx.element > 0 && this.type != AmmoConsumer.AmmoConsumeType.INFINITE && (!(shooter instanceof Player) || !((Player)shooter).isCreative())) {
         if (this.type == AmmoConsumer.AmmoConsumeType.INVALID) {
            Mod.LOGGER.warn("consume ammo failed: invalid AmmoConsumeType");
            return 0;
         } else {
            int consumed = 0;
            if (this.type == AmmoConsumer.AmmoConsumeType.PLAYER_AMMO && shooter instanceof Player) {
               if (this.playerAmmoType != null) {
                  Ammo var10000 = this.playerAmmoType;
                  Intrinsics.checkNotNull(this.playerAmmoType);
                  int current = var10000.get((Player)shooter);
                  consumed = Math.min(current, countx.element);
                  countx.element -= consumed;
                  var10000 = this.playerAmmoType;
                  Intrinsics.checkNotNull(this.playerAmmoType);
                  var10000.add((Player)shooter, -consumed);
               } else {
                  Mod.LOGGER.warn("consume player ammo failed: invalid player ammo type");
               }
            }

            if (this.type == AmmoConsumer.AmmoConsumeType.ENERGY) {
               Object var9 = data.getEnergyProvider(shooter).map(AmmoConsumer::consume$lambda$1).orElse(0);
               Intrinsics.checkNotNullExpressionValue(var9, "orElse(...)");
               return ((Number)var9).intValue();
            } else {
               IItemHandler handler = (IItemHandler)shooter.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
               if (handler != null) {
                  return consumed + this.consume(data, handler, countx.element);
               } else {
                  Mod.LOGGER.warn("consume ammo failed: invalid item handler for entity {}", shooter);
                  return consumed;
               }
            }
         }
      } else {
         return 0;
      }
   }

   public final int consume(@NotNull GunData data, @NotNull IItemHandler handler, int count) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(handler, "handler");
      if (!this.initialized) {
         this.init();
      }

      if (this.type != AmmoConsumer.AmmoConsumeType.INVALID
         && this.type != AmmoConsumer.AmmoConsumeType.INFINITE
         && this.type != AmmoConsumer.AmmoConsumeType.EMPTY
         && count > 0) {
         switch (this.type) {
            case PLAYER_AMMO: {
               int consumed = InventoryTool.consumeAmmoItem(handler, this.playerAmmoType, count);
               int rest = consumed - count;
               data.virtualAmmo.add(rest);
               return count;
            }
            case ENERGY: {
               Object consumed = data.stack.getCapability(ForgeCapabilities.ENERGY).map(AmmoConsumer::consume$lambda$3).orElse(0);
               Intrinsics.checkNotNullExpressionValue(consumed, "orElse(...)");
               return ((Number)consumed).intValue();
            }
            default:
               return InventoryTool.consumeItem(handler, AmmoConsumer::consume$lambda$4, count);
         }
      } else {
         return 0;
      }
   }

   public final int count(@NotNull GunData data, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (!this.initialized) {
         this.init();
      }

      if (this.type == AmmoConsumer.AmmoConsumeType.INFINITE) {
         return Integer.MAX_VALUE;
      } else if (entity != null && this.type != AmmoConsumer.AmmoConsumeType.EMPTY) {
         int playerAmmoCount = 0;
         if (this.type == AmmoConsumer.AmmoConsumeType.PLAYER_AMMO && entity instanceof Player) {
            Ammo var4 = this.playerAmmoType;
            Intrinsics.checkNotNull(this.playerAmmoType);
            playerAmmoCount = var4.get((Player)entity);
         } else if (this.type == AmmoConsumer.AmmoConsumeType.ENERGY) {
            Object var10000 = data.getEnergyProvider(entity).map(AmmoConsumer::count$lambda$6).orElse(0);
            Intrinsics.checkNotNullExpressionValue(var10000, "orElse(...)");
            return ((Number)var10000).intValue();
         }

         return playerAmmoCount + this.count(data, (IItemHandler)entity.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null));
      } else {
         return 0;
      }
   }

   public final int count(@NotNull GunData data, @Nullable IItemHandler handler) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (!this.initialized) {
         this.init();
      }

      if (this.type == AmmoConsumer.AmmoConsumeType.INFINITE) {
         return Integer.MAX_VALUE;
      } else if (handler == null || this.type == AmmoConsumer.AmmoConsumeType.EMPTY) {
         return 0;
      } else if (this.type == AmmoConsumer.AmmoConsumeType.ITEM) {
         return InventoryTool.countItem(handler, AmmoConsumer::count$lambda$7);
      } else if (this.type == AmmoConsumer.AmmoConsumeType.ENERGY) {
         Object var10000 = data.stack.getCapability(ForgeCapabilities.ENERGY).map(AmmoConsumer::count$lambda$9).orElse(0);
         Intrinsics.checkNotNullExpressionValue(var10000, "orElse(...)");
         return ((Number)var10000).intValue();
      } else {
         return InventoryTool.countAmmoItem(handler, this.playerAmmoType);
      }
   }

   public final int withdraw(@NotNull Entity ammoSupplier, int count) {
      Intrinsics.checkNotNullParameter(ammoSupplier, "ammoSupplier");
      if (!this.initialized) {
         this.init();
      }

      if (this.type == AmmoConsumer.AmmoConsumeType.INVALID
         || this.type == AmmoConsumer.AmmoConsumeType.INFINITE
         || this.type == AmmoConsumer.AmmoConsumeType.EMPTY
         || this.type == AmmoConsumer.AmmoConsumeType.ENERGY
         || count <= 0) {
         return 0;
      } else if (!(ammoSupplier instanceof Player)) {
         IItemHandler itemHandler = (IItemHandler)ammoSupplier.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
         if (itemHandler != null) {
            return this.withdraw(itemHandler, count);
         } else {
            Mod.LOGGER.warn("withdraw ammo failed: invalid item handler");
            return 0;
         }
      } else if (this.type != AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
         return InventoryTool.insertItem((Player)ammoSupplier, this.stack, count);
      } else {
         Ammo ammoType = this.playerAmmoType;
         if (ammoType == null) {
            Mod.LOGGER.warn("withdraw player ammo failed: invalid player ammo type");
            return 0;
         } else {
            int previousPlayerAmmo = ammoType.get((Player)ammoSupplier);
            int availablePlayerAmmoSpace = (int)RangesKt.coerceIn((long)ammoType.getLimit() - previousPlayerAmmo, 0L, 2147483647L);
            int countToWithdraw = Math.min(count, availablePlayerAmmoSpace);
            ammoType.add((Player)ammoSupplier, countToWithdraw);
            int addedPlayerAmmo = (int)RangesKt.coerceIn((long)ammoType.get((Player)ammoSupplier) - previousPlayerAmmo, 0L, countToWithdraw);
            int restItemCount = count - addedPlayerAmmo;
            int insertedItemCount = restItemCount > 0 ? InventoryTool.insertItem((Player)ammoSupplier, ammoType.getItemStack(), restItemCount) : 0;
            return addedPlayerAmmo + insertedItemCount;
         }
      }
   }

   public final int withdraw(@NotNull IItemHandler handler, int count) {
      Intrinsics.checkNotNullParameter(handler, "handler");
      if (!this.initialized) {
         this.init();
      }

      if (this.type != AmmoConsumer.AmmoConsumeType.INVALID
         && this.type != AmmoConsumer.AmmoConsumeType.INFINITE
         && this.type != AmmoConsumer.AmmoConsumeType.EMPTY
         && this.type != AmmoConsumer.AmmoConsumeType.ENERGY
         && count > 0) {
         ItemStack var4;
         if (this.type == AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
            Ammo var10000 = this.playerAmmoType;
            Intrinsics.checkNotNull(this.playerAmmoType);
            var4 = var10000.getItemStack();
         } else {
            var4 = this.stack;
         }

         ItemStack stackToInsert = var4;
         return InventoryTool.insertItem(handler, stackToInsert, count);
      } else {
         return 0;
      }
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getJsonPropModifier$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getProjectileBeltJsonPropModifier$annotations() {
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      if (this.projectile != null) {
         Prop var10001 = GunProp.PROJECTILE;
         StringToObject var10002 = this.projectile;
         Intrinsics.checkNotNull(this.projectile);
         modifier.set(var10001, var10002.value);
      }

      this.jsonPropModifier.update(this.override);
      this.jsonPropModifier.modifyProperty(modifier);
   }

   public final void modifyProjectileBeltProperties(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      if (this.projectile != null) {
         Prop var10001 = GunProp.PROJECTILE;
         StringToObject var10002 = this.projectile;
         Intrinsics.checkNotNull(this.projectile);
         modifier.set(var10001, var10002.value);
      }

      if (this.override != null) {
         JsonObject source = this.override;
         JsonObject filtered = new JsonObject();

         for (Entry var5 : source.entrySet()) {
            Intrinsics.checkNotNull(var5);
            String key = (String)var5.getKey();
            JsonElement value = (JsonElement)var5.getValue();
            if (PROJECTILE_BELT_PROPERTY_NAMES.contains(key)) {
               filtered.add(key, value.deepCopy());
            }
         }

         if (filtered.size() != 0) {
            this.projectileBeltJsonPropModifier.update(filtered);
            this.projectileBeltJsonPropModifier.modifyProperty(modifier);
         }
      }
   }

   public final void init() {
      if (this.ammo != null) {
         Pattern var10000 = AMMO_PATTERN;
         String var10001 = this.ammo;
         Intrinsics.checkNotNull(this.ammo);
         String $this$trim$iv = var10001;
         Pattern var13 = var10000;
         int $i$f$trim = 0;
         CharSequence $this$trim$iv$iv = $this$trim$iv;
         int $i$f$trimx = 0;
         int startIndex$iv$iv = 0;
         int endIndex$iv$iv = $this$trim$iv$iv.length() - 1;
         boolean startFound$iv$iv = false;

         while (startIndex$iv$iv <= endIndex$iv$iv) {
            int index$iv$iv = !startFound$iv$iv ? startIndex$iv$iv : endIndex$iv$iv;
            char it = $this$trim$iv$iv.charAt(index$iv$iv);
            int $i$a$-trim-AmmoConsumer$init$matcher$1 = 0;
            boolean match$iv$iv = Intrinsics.compare(it, 32) <= 0;
            if (!startFound$iv$iv) {
               if (!match$iv$iv) {
                  startFound$iv$iv = true;
               } else {
                  startIndex$iv$iv++;
               }
            } else {
               if (!match$iv$iv) {
                  break;
               }

               endIndex$iv$iv--;
            }
         }

         Matcher var39 = var13.matcher($this$trim$iv$iv.subSequence(startIndex$iv$iv, endIndex$iv$iv + 1).toString());
         Intrinsics.checkNotNullExpressionValue(var39, "matcher(...)");
         Matcher matcher = var39;
         if (!matcher.matches()) {
            Mod.LOGGER.warn("invalid ammo value: {}", this.ammo);
         } else {
            String var40 = matcher.group("count");
            Intrinsics.checkNotNullExpressionValue(var40, "group(...)");
            $this$trim$iv = var40;
            $i$f$trim = 0;
            $this$trim$iv$iv = $this$trim$iv;
            $i$f$trimx = 0;
            startIndex$iv$iv = 0;
            endIndex$iv$iv = $this$trim$iv$iv.length() - 1;
            startFound$iv$iv = false;

            while (startIndex$iv$iv <= endIndex$iv$iv) {
               int index$iv$iv = !startFound$iv$iv ? startIndex$iv$iv : endIndex$iv$iv;
               char it = $this$trim$iv$iv.charAt(index$iv$iv);
               int $i$a$-trim-AmmoConsumer$init$numStr$1 = 0;
               boolean match$iv$iv = Intrinsics.compare(it, 32) <= 0;
               if (!startFound$iv$iv) {
                  if (!match$iv$iv) {
                     startFound$iv$iv = true;
                  } else {
                     startIndex$iv$iv++;
                  }
               } else {
                  if (!match$iv$iv) {
                     break;
                  }

                  endIndex$iv$iv--;
               }
            }

            String numStr = $this$trim$iv$iv.subSequence(startIndex$iv$iv, endIndex$iv$iv + 1).toString();
            this.loadAmount = Mth.clamp(numStr.length() == 0 ? 1 : Integer.parseInt(numStr), 1, Integer.MAX_VALUE);
            $this$trim$iv = matcher.group("prefix");
            String id = matcher.group("id");
            String data = matcher.group("data");
            Intrinsics.checkNotNull($this$trim$iv);
            if (StringsKt.isBlank($this$trim$iv)) {
               label153: {
                  label152: {
                     label151: {
                        Intrinsics.checkNotNull(id);
                        var10001 = id.toLowerCase(Locale.ROOT);
                        Intrinsics.checkNotNullExpressionValue(var10001, "toLowerCase(...)");
                        String var22 = var10001;
                        switch (var22.hashCode()) {
                           case -1298713976:
                              if (var22.equals("energy")) {
                                 break label151;
                              }
                              break;
                           case 3263:
                              if (var22.equals("fe")) {
                                 break label151;
                              }
                              break;
                           case 3636:
                              if (var22.equals("rf")) {
                                 break label151;
                              }
                              break;
                           case 96634189:
                              if (var22.equals("empty")) {
                                 var43 = AmmoConsumer.AmmoConsumeType.EMPTY;
                                 break label153;
                              }
                              break;
                           case 173173268:
                              if (var22.equals("infinite")) {
                                 break label152;
                              }
                              break;
                           case 173173288:
                              if (var22.equals("infinity")) {
                                 break label152;
                              }
                        }

                        var43 = AmmoConsumer.AmmoConsumeType.INVALID;
                        break label153;
                     }

                     var43 = AmmoConsumer.AmmoConsumeType.ENERGY;
                     break label153;
                  }

                  var43 = AmmoConsumer.AmmoConsumeType.INFINITE;
               }

               this.type = var43;
               if (this.type != AmmoConsumer.AmmoConsumeType.INVALID) {
                  return;
               }
            }

            if (Intrinsics.areEqual("@", $this$trim$iv)) {
               this.playerAmmoType = Ammo.getType(id);
               if (this.playerAmmoType == null) {
                  Mod.LOGGER.warn("invalid player ammo type: {}", id);
                  return;
               }

               this.type = AmmoConsumer.AmmoConsumeType.PLAYER_AMMO;
               Ammo var44 = this.playerAmmoType;
               Intrinsics.checkNotNull(this.playerAmmoType);
               this.stack = var44.getItemStack();
            } else {
               ResourceLocation location = ResourceLocation.tryParse(id);
               if (location == null) {
                  Mod.LOGGER.warn("invalid item id: {}", id);
                  return;
               }

               Item item = (Item)ForgeRegistries.ITEMS.getValue(location);
               if (item == Items.AIR) {
                  Mod.LOGGER.warn("invalid item: {}", id);
                  return;
               }

               Intrinsics.checkNotNull(item);
               this.stack = new ItemStack((ItemLike)item);
               Intrinsics.checkNotNull(data);
               if (data.length() != 0) {
                  try {
                     CompoundTag tag = NbtUtils.snbtToStructure(data);
                     tag.putString("id", location.toString());
                     tag.putInt("count", 1);
                     this.stack = ItemStack.of(tag);
                  } catch (CommandSyntaxException var14) {
                     Mod.LOGGER.warn("invalid item data {}: {}", data, var14.getMessage());
                     return;
                  }
               }

               this.type = AmmoConsumer.AmmoConsumeType.ITEM;
            }

            String physicalName = this.consumptionItem;
            if (physicalName != null) {
               if (this.type != AmmoConsumer.AmmoConsumeType.ITEM && this.type != AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
                  Mod.LOGGER.warn("ConsumptionItem requires item or player-ammo selector: {}", this.ammo);
                  return;
               }

               ResourceLocation physicalId = ResourceLocation.tryParse(physicalName);
               Item var41;
               if (physicalId != null) {
                  IForgeRegistry var33 = ForgeRegistries.ITEMS;
                  int $i$a$-let-AmmoConsumer$init$physicalItem$1 = 0;
                  var41 = (Item)var33.getValue(physicalId);
               } else {
                  var41 = null;
               }

               Item physicalItem = var41;
               if (physicalId == null || physicalItem == null || physicalItem == Items.AIR) {
                  Mod.LOGGER.warn("invalid consumption item: {}", physicalName);
                  return;
               }

               this.stack = new ItemStack((ItemLike)physicalItem);
               this.type = AmmoConsumer.AmmoConsumeType.ITEM;
            }

            this.initialized = true;
         }
      }
   }

   @Override
   public void deserializeFromString(@Nullable String str) {
      this.ammo = str;
      this.init();
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AmmoConsumer self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : self.ammo != null) {
         output.encodeNullableSerializableElement(serialDesc, 0, (SerializationStrategy)StringSerializer.INSTANCE, self.ammo);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.consumptionItem != null) {
         output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)StringSerializer.INSTANCE, self.consumptionItem);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : !Intrinsics.areEqual(self.ammoSlot, "Default")) {
         output.encodeStringElement(serialDesc, 2, self.ammoSlot);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.projectile != null) {
         output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)var3[3], self.projectile);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : self.override != null) {
         output.encodeNullableSerializableElement(serialDesc, 4, (SerializationStrategy)GsonObjectSerializer.INSTANCE, self.override);
      }

      boolean var10000;
      if (output.shouldEncodeElementDefault(serialDesc, 5)) {
         var10000 = true;
      } else {
         String var4 = self.icon;
         String var10001 = Mod.Companion.loc("textures/overlay/vehicle/weapon/icons/empty.png").toString();
         Intrinsics.checkNotNullExpressionValue(var10001, "toString(...)");
         var10000 = !Intrinsics.areEqual(var4, var10001);
      }

      if (var10000) {
         output.encodeStringElement(serialDesc, 5, self.icon);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : !self.shouldUnload) {
         output.encodeBooleanElement(serialDesc, 6, self.shouldUnload);
      }
   }

   // $VF: synthetic method
   public AmmoConsumer(
      int seen0,
      String ammo,
      String consumptionItem,
      String ammoSlot,
      StringToObject projectile,
      JsonObject override,
      String icon,
      boolean shouldUnload,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, AmmoConsumer.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.ammo = null;
      } else {
         this.ammo = ammo;
      }

      if ((seen0 & 2) == 0) {
         this.consumptionItem = null;
      } else {
         this.consumptionItem = consumptionItem;
      }

      if ((seen0 & 4) == 0) {
         this.ammoSlot = "Default";
      } else {
         this.ammoSlot = ammoSlot;
      }

      if ((seen0 & 8) == 0) {
         this.projectile = null;
      } else {
         this.projectile = projectile;
      }

      if ((seen0 & 16) == 0) {
         this.override = null;
      } else {
         this.override = override;
      }

      if ((seen0 & 32) == 0) {
         String var10001 = Mod.Companion.loc("textures/overlay/vehicle/weapon/icons/empty.png").toString();
         Intrinsics.checkNotNullExpressionValue(var10001, "toString(...)");
         this.icon = var10001;
      } else {
         this.icon = icon;
      }

      if ((seen0 & 64) == 0) {
         this.shouldUnload = true;
      } else {
         this.shouldUnload = shouldUnload;
      }

      this.type = AmmoConsumer.AmmoConsumeType.EMPTY;
      this.loadAmount = 1;
      this.initialized = false;
      this.playerAmmoType = null;
      ItemStack var10 = ItemStack.EMPTY;
      Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
      this.stack = var10;
      this.jsonPropModifier = new JsonPropertyModifier<>(GunProp.Companion.getEntries());
      this.projectileBeltJsonPropModifier = new JsonPropertyModifier<>(GunProp.Companion.getEntries());
   }

   private static final Integer consume$lambda$0(IntRef $count, IEnergyStorage it) {
      Intrinsics.checkNotNullParameter($count, "$count");
      Intrinsics.checkNotNullParameter(it, "it");
      return it.extractEnergy($count.element, false);
   }

   private static final Integer consume$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Integer)$tmp0.invoke(p0);
   }

   private static final Integer consume$lambda$2(int $count, IEnergyStorage it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.extractEnergy($count, false);
   }

   private static final Integer consume$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Integer)$tmp0.invoke(p0);
   }

   private static final boolean consume$lambda$4(AmmoConsumer this$0, ItemStack stack) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(stack);
      return this$0.isAmmoItem(stack);
   }

   private static final Integer count$lambda$5(IEnergyStorage it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getEnergyStored();
   }

   private static final Integer count$lambda$6(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Integer)$tmp0.invoke(p0);
   }

   private static final boolean count$lambda$7(AmmoConsumer this$0, ItemStack stack) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(stack);
      return this$0.isAmmoItem(stack);
   }

   private static final Integer count$lambda$8(IEnergyStorage it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getEnergyStored();
   }

   private static final Integer count$lambda$9(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Integer)$tmp0.invoke(p0);
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null, null, null, StringToObject.Companion.serializer((KSerializer)ProjectileInfo.$serializer.INSTANCE), null, null, null
      };
      $childSerializers = var0;
      String[] var1 = new String[]{
         "Projectile",
         "Velocity",
         "Damage",
         "Headshot",
         "Gravity",
         "ProjectileLife",
         "ShellType",
         "ApDurability",
         "ExplosionDamage",
         "ExplosionRadius",
         "ProximityFuzeRadius",
         "ProximityArmDistance",
         "TntEquivalentKg",
         "BypassesArmor",
         "Spread",
         "SpreadAmount",
         "SpreadAngle",
         "AddShooterDeltaMovement"
      };
      PROJECTILE_BELT_PROPERTY_NAMES = SetsKt.setOf(var1);
      Pattern var10000 = Pattern.compile("^(?<count>(\\d+)?)\\s*(?<prefix>[@#]?)(?<id>\\w+(:\\w+)?)\\s*(?<data>(\\{.*})?)$");
      Intrinsics.checkNotNullExpressionValue(var10000, "compile(...)");
      AMMO_PATTERN = var10000;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AmmoConsumer> {
      @NotNull
      public static final AmmoConsumer.$serializer INSTANCE = new AmmoConsumer.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AmmoConsumer value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AmmoConsumer.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AmmoConsumer deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         String var8 = null;
         StringToObject var9 = null;
         JsonObject var10 = null;
         String var11 = null;
         boolean var12 = false;
         CompositeDecoder var13 = decoder.beginStructure(var2);
         KSerializer[] var14 = AmmoConsumer.$childSerializers;
         if (var13.decodeSequentially()) {
            var6 = (String)var13.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)StringSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (String)var13.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)StringSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = var13.decodeStringElement(var2, 2);
            var5 |= 4;
            var9 = (StringToObject)var13.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)var14[3], var9);
            var5 |= 8;
            var10 = (JsonObject)var13.decodeNullableSerializableElement(var2, 4, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var10);
            var5 |= 16;
            var11 = var13.decodeStringElement(var2, 5);
            var5 |= 32;
            var12 = var13.decodeBooleanElement(var2, 6);
            var5 |= 64;
         } else {
            while (var3) {
               int var4 = var13.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (String)var13.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)StringSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (String)var13.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)StringSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var13.decodeStringElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (StringToObject)var13.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)var14[3], var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (JsonObject)var13.decodeNullableSerializableElement(var2, 4, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var10);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var13.decodeStringElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = var13.decodeBooleanElement(var2, 6);
                     var5 |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var13.endStructure(var2);
         return new AmmoConsumer(var5, var6, var7, var8, var9, var10, var11, var12, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = AmmoConsumer.$childSerializers;
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE),
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(var1[3]),
            BuiltinSerializersKt.getNullable(GsonObjectSerializer.INSTANCE),
            StringSerializer.INSTANCE,
            BooleanSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AmmoConsumer)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor("com.atsuishio.superbwarfare.data.gun.AmmoConsumer", INSTANCE, 7);
         var0.addElement("Ammo", true);
         var0.addElement("ConsumptionItem", true);
         var0.addElement("AmmoSlot", true);
         var0.addElement("Projectile", true);
         var0.addElement("Override", true);
         var0.addElement("Icon", true);
         var0.addElement("ShouldUnload", true);
         var0.pushClassAnnotation(
            new STOFactory(Reflection.getOrCreateKotlinClass(AmmoConsumer.AmmoConsumerInstanceBuilder.class)) {
               // $VF: synthetic field
               private final Class<?> factory;

               {
                  Intrinsics.checkNotNullParameter(factory, "factory");
                  this.factory = JvmClassMappingKt.getJavaClass(factory);
               }

               // $VF: synthetic method
               @Override
               public final Class factory() {
                  return this.factory;
               }

               @Override
               public final boolean equals(@Nullable Object other) {
                  return !(other instanceof STOFactory var2)
                     ? false
                     : Intrinsics.areEqual(Reflection.getOrCreateKotlinClass(this.factory()), Reflection.getOrCreateKotlinClass(var2.factory()));
               }

               @Override
               public final int hashCode() {
                  return "factory".hashCode() * 127 ^ this.factory.hashCode();
               }

               @NotNull
               @Override
               public final String toString() {
                  return "@com.atsuishio.superbwarfare.data.STOFactory(factory=" + this.factory + ")";
               }

               // $VF: synthetic method
               @Override
               public final Class annotationType() {
                  return STOFactory.class;
               }
            }
         );
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static enum AmmoConsumeType {
      INVALID,
      EMPTY,
      INFINITE,
      PLAYER_AMMO,
      ITEM,
      ENERGY;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<AmmoConsumer.AmmoConsumeType> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AmmoConsumer.AmmoConsumeType[] $values() {
         return new AmmoConsumer.AmmoConsumeType[]{INVALID, EMPTY, INFINITE, PLAYER_AMMO, ITEM, ENERGY};
      }
   }

      public static final class AmmoConsumerInstanceBuilder implements StringInstanceBuilder<AmmoConsumer> {
      @NotNull
      public static final AmmoConsumer.AmmoConsumerInstanceBuilder INSTANCE = new AmmoConsumer.AmmoConsumerInstanceBuilder();

      private AmmoConsumerInstanceBuilder() {
      }

      @NotNull
      public AmmoConsumer fromString(@NotNull String value) {
         Intrinsics.checkNotNullParameter(value, "value");
         AmmoConsumer var2 = new AmmoConsumer();
         int $i$a$-apply-AmmoConsumer$AmmoConsumerInstanceBuilder$fromString$1 = 0;
         var2.setAmmo(value);
         var2.init();
         return var2;
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public Object fromString(String value) {
         return this.fromString(value);
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final AmmoConsumer getINVALID() {
         return AmmoConsumer.INVALID;
      }

      @NotNull
      public final KSerializer<AmmoConsumer> serializer() {
         return (KSerializer<AmmoConsumer>)AmmoConsumer.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[AmmoConsumer.AmmoConsumeType.values().length];

         try {
            var0[AmmoConsumer.AmmoConsumeType.PLAYER_AMMO.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[AmmoConsumer.AmmoConsumeType.ENERGY.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
