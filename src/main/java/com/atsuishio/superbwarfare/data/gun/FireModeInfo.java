package com.atsuishio.superbwarfare.data.gun;

import com.atsuishio.superbwarfare.data.DeserializeFromString;
import com.atsuishio.superbwarfare.data.JsonPropertyModifier;
import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.PropertyModifier;
import com.atsuishio.superbwarfare.data.STOFactory;
import com.atsuishio.superbwarfare.data.StringInstanceBuilder;
import com.atsuishio.superbwarfare.serialization.kserializer.GsonObjectSerializer;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmClassMappingKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@STOFactory(factory = FireModeInfo.FireModeInfoInstanceBuilder.class)
@Serializable
public final class FireModeInfo implements DeserializeFromString, PropertyModifier<GunData, DefaultGunData> {
   @NotNull
   public static final FireModeInfo.Companion Companion = new FireModeInfo.Companion(null);
   @SerializedName("Mode")
   @JvmField
   @NotNull
   public FireMode mode = FireMode.SEMI;
   @SerializedName("Name")
   @JvmField
   @NotNull
   public String name = "Semi";
   @SerializedName("Override")
   @Nullable
   private JsonObject override;
   @NotNull
   private final transient JsonPropertyModifier<GunData, DefaultGunData> jsonPropModifier = new JsonPropertyModifier<>(GunProp.Companion.getEntries());
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public FireModeInfo() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Mode")
   public static void getMode$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Name")
   public static void getName$annotations() {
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

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getJsonPropModifier$annotations() {
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      this.jsonPropModifier.update(this.override);
      this.jsonPropModifier.modifyProperty(modifier);
   }

   @Override
   public void deserializeFromString(@NotNull String str) {
      Intrinsics.checkNotNullParameter(str, "str");
      this.mode = FireMode.Companion.tryParse(str);
      this.name = str;
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FireModeInfo self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : self.mode != FireMode.SEMI) {
         output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)var3[0], self.mode);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : !Intrinsics.areEqual(self.name, "Semi")) {
         output.encodeStringElement(serialDesc, 1, self.name);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : self.override != null) {
         output.encodeNullableSerializableElement(serialDesc, 2, (SerializationStrategy)GsonObjectSerializer.INSTANCE, self.override);
      }
   }

   // $VF: synthetic method
   public FireModeInfo(int seen0, FireMode mode, String name, JsonObject override, SerializationConstructorMarker serializationConstructorMarker) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, FireModeInfo.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.mode = FireMode.SEMI;
      } else {
         this.mode = mode;
      }

      if ((seen0 & 2) == 0) {
         this.name = "Semi";
      } else {
         this.name = name;
      }

      if ((seen0 & 4) == 0) {
         this.override = null;
      } else {
         this.override = override;
      }

      this.jsonPropModifier = new JsonPropertyModifier<>(GunProp.Companion.getEntries());
   }

   static {
      KSerializer[] var0 = new KSerializer[]{FireMode.Companion.serializer(), null, null};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FireModeInfo> {
      @NotNull
      public static final FireModeInfo.$serializer INSTANCE = new FireModeInfo.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FireModeInfo value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FireModeInfo.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FireModeInfo deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         FireMode var6 = null;
         String var7 = null;
         JsonObject var8 = null;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         KSerializer[] var10 = FireModeInfo.$childSerializers;
         if (var9.decodeSequentially()) {
            var6 = (FireMode)var9.decodeSerializableElement(var2, 0, (DeserializationStrategy)var10[0], var6);
            var5 |= 1;
            var7 = var9.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = (JsonObject)var9.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var8);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var9.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (FireMode)var9.decodeSerializableElement(var2, 0, (DeserializationStrategy)var10[0], var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var9.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (JsonObject)var9.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var9.endStructure(var2);
         return new FireModeInfo(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = FireModeInfo.$childSerializers;
         return new KSerializer[]{var1[0], StringSerializer.INSTANCE, BuiltinSerializersKt.getNullable(GsonObjectSerializer.INSTANCE)};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FireModeInfo)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor("com.atsuishio.superbwarfare.data.gun.FireModeInfo", INSTANCE, 3);
         var0.addElement("Mode", true);
         var0.addElement("Name", true);
         var0.addElement("Override", true);
         var0.pushClassAnnotation(
            new STOFactory(Reflection.getOrCreateKotlinClass(FireModeInfo.FireModeInfoInstanceBuilder.class)) {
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
      public final KSerializer<FireModeInfo> serializer() {
         return (KSerializer<FireModeInfo>)FireModeInfo.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class FireModeInfoInstanceBuilder implements StringInstanceBuilder<FireModeInfo> {
      @NotNull
      public static final FireModeInfo.FireModeInfoInstanceBuilder INSTANCE = new FireModeInfo.FireModeInfoInstanceBuilder();

      private FireModeInfoInstanceBuilder() {
      }

      @NotNull
      public FireModeInfo fromString(@NotNull String value) {
         Intrinsics.checkNotNullParameter(value, "value");
         FireModeInfo var2 = new FireModeInfo();
         int $i$a$_apply_FireModeInfo$FireModeInfoInstanceBuilder$fromString$1 = 0;
         var2.mode = FireMode.Companion.tryParse(value);
         var2.name = value;
         return var2;
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public Object fromString(String value) {
         return this.fromString(value);
      }
   }
}
