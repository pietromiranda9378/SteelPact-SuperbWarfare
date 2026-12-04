package com.atsuishio.superbwarfare.entity.vehicle.damage;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.DeserializeFromString;
import com.atsuishio.superbwarfare.data.STOFactory;
import com.atsuishio.superbwarfare.data.StringInstanceBuilder;
import com.google.gson.annotations.SerializedName;
import java.lang.annotation.Annotation;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmClassMappingKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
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
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@STOFactory(factory = DamageModify.DamageModifyInstanceBuilder.class)
@Serializable
public final class DamageModify implements DeserializeFromString {
   @NotNull
   public static final DamageModify.Companion Companion = new DamageModify.Companion(null);
   @SerializedName("Value")
   private float value;
   @SerializedName("Type")
   @Nullable
   private DamageModify.ModifyType type = DamageModify.ModifyType.IMMUNITY;
   @SerializedName("Source")
   @NotNull
   private String source = "All";
   @Nullable
   private transient String entityId = "";
   @Nullable
   private transient DamageModify.SourceType sourceType;
   @Nullable
   private transient TagKey<DamageType> sourceTagKey;
   @Nullable
   private transient ResourceKey<DamageType> sourceKey;
   @Nullable
   private transient TagKey<EntityType<?>> entityTag;
   @Nullable
   private transient Function<DamageSource, Boolean> condition;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;
   @NotNull
   private static final Pattern MODIFY_PATTERN;

   @Override
   public void deserializeFromString(@NotNull String str) {
      Intrinsics.checkNotNullParameter(str, "str");
      Matcher var10000 = MODIFY_PATTERN.matcher(StringsKt.trim(str).toString());
      Intrinsics.checkNotNullExpressionValue(var10000, "matcher(...)");
      Matcher matcher = var10000;
      if (!matcher.matches()) {
         Mod.LOGGER.warn("invalid damage modify: {}", str);
      } else {
         String operator;
         String value;
         DamageModify.ModifyType var10001;
         label47: {
            label46: {
               String var8 = matcher.group("prefix");
               Intrinsics.checkNotNullExpressionValue(var8, "group(...)");
               String prefix = StringsKt.trim(var8).toString();
               String var9 = matcher.group("id");
               Intrinsics.checkNotNullExpressionValue(var9, "group(...)");
               String id = StringsKt.trim(var9).toString();
               String var10 = matcher.group("operator");
               Intrinsics.checkNotNullExpressionValue(var10, "group(...)");
               operator = StringsKt.trim(var10).toString();
               String var11 = matcher.group("value");
               Intrinsics.checkNotNullExpressionValue(var11, "group(...)");
               value = StringsKt.trim(var11).toString();
               this.source = prefix + id;
               this.generateSourceType();
               switch (operator.hashCode()) {
                  case 42:
                     if (operator.equals("*")) {
                        var10001 = DamageModify.ModifyType.MULTIPLY;
                        break label47;
                     }
                     break;
                  case 43:
                     if (operator.equals("+")) {
                        break label46;
                     }
                  case 44:
                  default:
                     break;
                  case 45:
                     if (operator.equals("-")) {
                        break label46;
                     }
               }

               var10001 = Intrinsics.areEqual(value, "0") ? DamageModify.ModifyType.IMMUNITY : DamageModify.ModifyType.INVALID;
               break label47;
            }

            var10001 = DamageModify.ModifyType.REDUCE;
         }

         this.type = var10001;
         if (this.type == DamageModify.ModifyType.INVALID) {
            Mod.LOGGER.warn("invalid damage modify: {}", str);
         } else {
            this.value = value.length() == 0 ? 0.0F : Float.parseFloat(value) * (Intrinsics.areEqual(operator, "+") ? -1 : 1);
         }
      }
   }

   public final float getValue() {
      return this.value;
   }

   public final void setValue(float var1) {
      this.value = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Value")
   public static void getValue$annotations() {
   }

   @Nullable
   public final DamageModify.ModifyType getType() {
      return this.type;
   }

   public final void setType(@Nullable DamageModify.ModifyType var1) {
      this.type = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Type")
   public static void getType$annotations() {
   }

   @NotNull
   public final String getSource() {
      return this.source;
   }

   public final void setSource(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.source = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Source")
   public static void getSource$annotations() {
   }

   @Nullable
   public final String getEntityId() {
      return this.entityId;
   }

   public final void setEntityId(@Nullable String var1) {
      this.entityId = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getEntityId$annotations() {
   }

   @Nullable
   public final DamageModify.SourceType getSourceType() {
      return this.sourceType;
   }

   public final void setSourceType(@Nullable DamageModify.SourceType var1) {
      this.sourceType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getSourceType$annotations() {
   }

   @Nullable
   public final TagKey<DamageType> getSourceTagKey() {
      return this.sourceTagKey;
   }

   public final void setSourceTagKey(@Nullable TagKey<DamageType> var1) {
      this.sourceTagKey = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getSourceTagKey$annotations() {
   }

   @Nullable
   public final ResourceKey<DamageType> getSourceKey() {
      return this.sourceKey;
   }

   public final void setSourceKey(@Nullable ResourceKey<DamageType> var1) {
      this.sourceKey = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getSourceKey$annotations() {
   }

   @Nullable
   public final TagKey<EntityType<?>> getEntityTag() {
      return this.entityTag;
   }

   public final void setEntityTag(@Nullable TagKey<EntityType<?>> var1) {
      this.entityTag = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getEntityTag$annotations() {
   }

   @Nullable
   public final Function<DamageSource, Boolean> getCondition() {
      return this.condition;
   }

   public final void setCondition(@Nullable Function<DamageSource, Boolean> var1) {
      this.condition = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getCondition$annotations() {
   }

   public DamageModify() {
   }

   public DamageModify(@Nullable DamageModify.ModifyType type, float value) {
      this.type = type;
      this.value = value;
      this.sourceType = DamageModify.SourceType.ALL;
   }

   public DamageModify(@Nullable DamageModify.ModifyType type, float value, @Nullable TagKey<DamageType> sourceTagKey) {
      this.type = type;
      this.value = value;
      this.sourceTagKey = sourceTagKey;
      this.sourceType = DamageModify.SourceType.TAG_KEY;
   }

   public DamageModify(@Nullable DamageModify.ModifyType type, float value, @Nullable ResourceKey<DamageType> sourceKey) {
      this.type = type;
      this.value = value;
      this.sourceKey = sourceKey;
      this.sourceType = DamageModify.SourceType.RESOURCE_KEY;
   }

   public DamageModify(@Nullable DamageModify.ModifyType type, float value, @Nullable Function<DamageSource, Boolean> condition) {
      this.type = type;
      this.value = value;
      this.condition = condition;
      this.sourceType = DamageModify.SourceType.FUNCTION;
   }

   public DamageModify(@NotNull DamageModify.ModifyType type, float value, @Nullable String entityId) {
      Intrinsics.checkNotNullParameter(type, "type");
      super();
      this.type = DamageModify.ModifyType.IMMUNITY;
      this.source = "All";
      this.entityId = "";
      this.type = type;
      this.value = value;
      this.entityId = entityId;
      this.sourceType = DamageModify.SourceType.ENTITY_ID;
   }

   private final void generateSourceType() {
      if (StringsKt.startsWith$default(this.source, "#", false, 2, null)) {
         this.sourceType = DamageModify.SourceType.TAG_KEY;
         ResourceKey var10001 = Registries.DAMAGE_TYPE;
         String var10002 = this.source.substring(1);
         Intrinsics.checkNotNullExpressionValue(var10002, "substring(...)");
         this.sourceTagKey = TagKey.create(var10001, ResourceLocation.tryParse(var10002));
      } else if (StringsKt.startsWith$default(this.source, "@#", false, 2, null)) {
         this.sourceType = DamageModify.SourceType.ENTITY_TAG;
         ResourceKey var1 = Registries.ENTITY_TYPE;
         String var3 = this.source.substring(2);
         Intrinsics.checkNotNullExpressionValue(var3, "substring(...)");
         this.entityTag = TagKey.create(var1, ResourceLocation.tryParse(var3));
      } else if (StringsKt.startsWith$default(this.source, "@", false, 2, null)) {
         this.sourceType = DamageModify.SourceType.ENTITY_ID;
         String var2 = this.source.substring(1);
         Intrinsics.checkNotNullExpressionValue(var2, "substring(...)");
         this.entityId = var2;
      } else if (!Intrinsics.areEqual(this.source, "All")) {
         this.sourceType = DamageModify.SourceType.RESOURCE_KEY;
         this.sourceKey = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.tryParse(this.source));
      } else {
         this.sourceType = DamageModify.SourceType.ALL;
      }
   }

   public final boolean match(@Nullable DamageSource source) {
      if (source == null) {
         return false;
      } else {
         if (this.sourceType == null) {
            this.generateSourceType();
         }

         if (this.sourceType == null) {
            return false;
         } else {
            DamageModify.SourceType type = this.sourceType;
            boolean var10000;
            switch (type) {
               case TAG_KEY:
                  if (this.sourceTagKey == null) {
                     return false;
                  }

                  var10000 = source.is(this.sourceTagKey);
                  break;
               case RESOURCE_KEY:
                  if (this.sourceKey == null) {
                     return false;
                  }

                  var10000 = source.is(this.sourceKey);
                  break;
               case FUNCTION:
                  Function var7 = this.condition;
                  Intrinsics.checkNotNull(this.condition);
                  Object var8 = var7.apply(source);
                  Intrinsics.checkNotNullExpressionValue(var8, "apply(...)");
                  var10000 = (Boolean)var8;
                  break;
               case ENTITY_ID:
                  Entity directEntity = source.getDirectEntity();
                  Entity entity = source.getEntity();
                  var10000 = directEntity != null
                     ? Intrinsics.areEqual(EntityType.getKey(directEntity.getType()).toString(), this.entityId)
                     : (entity != null ? Intrinsics.areEqual(EntityType.getKey(entity.getType()).toString(), this.entityId) : false);
                  break;
               case ENTITY_TAG:
                  Entity var5 = source.getDirectEntity();
                  if (var5 != null) {
                     EntityType var6 = var5.getType();
                     if (var6 != null) {
                        if (this.entityTag == null) {
                           return false;
                        }

                        var10000 = var6.is(this.entityTag);
                        break;
                     }
                  }

                  var10000 = false;
                  break;
               case ALL:
                  var10000 = true;
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }

            return var10000;
         }
      }
   }

   public final float compute(float damage) {
      if (this.type == null) {
         return 0.0F;
      } else {
         return switch (this.type == null ? -1 : DamageModify.WhenMappings.$EnumSwitchMapping$1[this.type.ordinal()]) {
            case 1 -> 0.0F;
            case 2 -> Math.max(damage - this.value, 0.0F);
            case 3 -> damage * this.value;
            case 4 -> damage;
            default -> throw new IllegalStateException("invalid type!".toString());
         };
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(DamageModify self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : Float.compare(self.value, 0.0F) != 0) {
         output.encodeFloatElement(serialDesc, 0, self.value);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.type != DamageModify.ModifyType.IMMUNITY) {
         output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.type);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : !Intrinsics.areEqual(self.source, "All")) {
         output.encodeStringElement(serialDesc, 2, self.source);
      }
   }

   // $VF: synthetic method
   public DamageModify(int seen0, float value, DamageModify.ModifyType type, String source, SerializationConstructorMarker serializationConstructorMarker) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, DamageModify.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.value = 0.0F;
      } else {
         this.value = value;
      }

      if ((seen0 & 2) == 0) {
         this.type = DamageModify.ModifyType.IMMUNITY;
      } else {
         this.type = type;
      }

      if ((seen0 & 4) == 0) {
         this.source = "All";
      } else {
         this.source = source;
      }

      this.entityId = "";
      this.sourceType = null;
      this.sourceTagKey = null;
      this.sourceKey = null;
      this.entityTag = null;
      this.condition = null;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, DamageModify.ModifyType.Companion.serializer(), null};
      $childSerializers = var0;
      Pattern var10000 = Pattern.compile("^(?<prefix>(@#|#|@)?)(?<id>\\w+(:\\w+)?)\\s*(?<operator>[-*+]?)\\s*(?<value>([+-]?\\d+(\\.\\d*)?)?)$");
      Intrinsics.checkNotNullExpressionValue(var10000, "compile(...)");
      MODIFY_PATTERN = var10000;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<DamageModify> {
      @NotNull
      public static final DamageModify.$serializer INSTANCE = new DamageModify.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull DamageModify value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         DamageModify.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final DamageModify deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         float var6 = 0.0F;
         DamageModify.ModifyType var7 = null;
         String var8 = null;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         KSerializer[] var10 = DamageModify.$childSerializers;
         if (var9.decodeSequentially()) {
            var6 = var9.decodeFloatElement(var2, 0);
            var5 |= 1;
            var7 = (DamageModify.ModifyType)var9.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)var10[1], var7);
            var5 |= 2;
            var8 = var9.decodeStringElement(var2, 2);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var9.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var9.decodeFloatElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (DamageModify.ModifyType)var9.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)var10[1], var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var9.decodeStringElement(var2, 2);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var9.endStructure(var2);
         return new DamageModify(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = DamageModify.$childSerializers;
         return new KSerializer[]{FloatSerializer.INSTANCE, BuiltinSerializersKt.getNullable(var1[1]), StringSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (DamageModify)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify", INSTANCE, 3
         );
         var0.addElement("Value", true);
         var0.addElement("Type", true);
         var0.addElement("Source", true);
         var0.pushClassAnnotation(
            new STOFactory(Reflection.getOrCreateKotlinClass(DamageModify.DamageModifyInstanceBuilder.class)) {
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

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<DamageModify> serializer() {
         return (KSerializer<DamageModify>)DamageModify.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class DamageModifyInstanceBuilder implements StringInstanceBuilder<DamageModify> {
      @NotNull
      public static final DamageModify.DamageModifyInstanceBuilder INSTANCE = new DamageModify.DamageModifyInstanceBuilder();

      private DamageModifyInstanceBuilder() {
      }

      @NotNull
      public DamageModify fromString(@NotNull String value) {
         Intrinsics.checkNotNullParameter(value, "value");
         DamageModify var2 = new DamageModify();
         int $i$a$-apply-DamageModify$DamageModifyInstanceBuilder$fromString$1 = 0;
         Matcher var10000 = DamageModify.MODIFY_PATTERN.matcher(StringsKt.trim(value).toString());
         Intrinsics.checkNotNullExpressionValue(var10000, "matcher(...)");
         Matcher matcher = var10000;
         if (!matcher.matches()) {
            Mod.LOGGER.warn("invalid damage modify: {}", value);
         } else {
            String operator;
            String valuex;
            DamageModify.ModifyType var10001;
            label46: {
               label45: {
                  String var11 = matcher.group("prefix");
                  Intrinsics.checkNotNullExpressionValue(var11, "group(...)");
                  String prefix = StringsKt.trim(var11).toString();
                  String var12 = matcher.group("id");
                  Intrinsics.checkNotNullExpressionValue(var12, "group(...)");
                  String id = StringsKt.trim(var12).toString();
                  String var13 = matcher.group("operator");
                  Intrinsics.checkNotNullExpressionValue(var13, "group(...)");
                  operator = StringsKt.trim(var13).toString();
                  String var14 = matcher.group("value");
                  Intrinsics.checkNotNullExpressionValue(var14, "group(...)");
                  valuex = StringsKt.trim(var14).toString();
                  var2.setSource(prefix + id);
                  var2.generateSourceType();
                  switch (operator.hashCode()) {
                     case 42:
                        if (operator.equals("*")) {
                           var10001 = DamageModify.ModifyType.MULTIPLY;
                           break label46;
                        }
                        break;
                     case 43:
                        if (operator.equals("+")) {
                           break label45;
                        }
                     case 44:
                     default:
                        break;
                     case 45:
                        if (operator.equals("-")) {
                           break label45;
                        }
                  }

                  var10001 = Intrinsics.areEqual(valuex, "0") ? DamageModify.ModifyType.IMMUNITY : DamageModify.ModifyType.INVALID;
                  break label46;
               }

               var10001 = DamageModify.ModifyType.REDUCE;
            }

            var2.setType(var10001);
            if (var2.getType() == DamageModify.ModifyType.INVALID) {
               Mod.LOGGER.warn("invalid damage modify: {}", valuex);
            } else {
               var2.setValue(valuex.length() == 0 ? 0.0F : Float.parseFloat(valuex) * (Intrinsics.areEqual(operator, "+") ? -1 : 1));
            }
         }

         return var2;
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public Object fromString(String value) {
         return this.fromString(value);
      }
   }

   @Serializable
      public static enum ModifyType {
      @SerializedName("Immunity")
      @SerialName("Immunity")
      IMMUNITY,
      @SerializedName("Reduce")
      @SerialName("Reduce")
      REDUCE,
      @SerializedName("Multiply")
      @SerialName("Multiply")
      MULTIPLY,
      @SerializedName("Invalid")
      @SerialName("Invalid")
      INVALID;

      @NotNull
      public static final DamageModify.ModifyType.Companion Companion = new DamageModify.ModifyType.Companion(null);
      @NotNull
      private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, () -> {
         Enum[] var10001 = values();
         String[] var0 = new String[]{"Immunity", "Reduce", "Multiply", "Invalid"};
         Annotation[][] var1 = new Annotation[][]{null, null, null, null};
         return EnumsKt.createAnnotatedEnumSerializer("com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify.ModifyType", var10001, var0, var1, null);
      });
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<DamageModify.ModifyType> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final DamageModify.ModifyType[] $values() {
         return new DamageModify.ModifyType[]{IMMUNITY, REDUCE, MULTIPLY, INVALID};
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<DamageModify.ModifyType> serializer() {
            return this.get$cachedSerializer();
         }

         // $VF: synthetic method
         private final KSerializer get$cachedSerializer() {
            return (KSerializer)DamageModify.ModifyType.$cachedSerializer$delegate.getValue();
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static enum SourceType {
      TAG_KEY,
      RESOURCE_KEY,
      FUNCTION,
      ENTITY_ID,
      ENTITY_TAG,
      ALL;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<DamageModify.SourceType> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final DamageModify.SourceType[] $values() {
         return new DamageModify.SourceType[]{TAG_KEY, RESOURCE_KEY, FUNCTION, ENTITY_ID, ENTITY_TAG, ALL};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[DamageModify.SourceType.values().length];

         try {
            var0[DamageModify.SourceType.TAG_KEY.ordinal()] = 1;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[DamageModify.SourceType.RESOURCE_KEY.ordinal()] = 2;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[DamageModify.SourceType.FUNCTION.ordinal()] = 3;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[DamageModify.SourceType.ENTITY_ID.ordinal()] = 4;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[DamageModify.SourceType.ENTITY_TAG.ordinal()] = 5;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[DamageModify.SourceType.ALL.ordinal()] = 6;
         } catch (NoSuchFieldError var6) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[DamageModify.ModifyType.values().length];

         try {
            var0[DamageModify.ModifyType.IMMUNITY.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[DamageModify.ModifyType.REDUCE.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[DamageModify.ModifyType.MULTIPLY.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[DamageModify.ModifyType.INVALID.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
