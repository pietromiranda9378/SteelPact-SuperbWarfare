package com.atsuishio.superbwarfare.data.gun;

import com.atsuishio.superbwarfare.data.DeserializeFromString;
import com.atsuishio.superbwarfare.data.IDBasedData;
import com.atsuishio.superbwarfare.data.STOFactory;
import com.atsuishio.superbwarfare.data.StringInstanceBuilder;
import com.atsuishio.superbwarfare.serialization.kserializer.GsonObjectSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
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
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@STOFactory(factory = ProjectileInfo.ProjectileInfoInstanceBuilder.class)
@Serializable
public final class ProjectileInfo implements IDBasedData<ProjectileInfo>, DeserializeFromString {
   @NotNull
   public static final ProjectileInfo.Companion Companion = new ProjectileInfo.Companion(null);
   @SerializedName("Type")
   @NotNull
   private String itemId = "superbwarfare:projectile";
   @SerializedName("Data")
   @JvmField
   @Nullable
   public JsonObject data;
   @SerializedName("Profile")
   @Nullable
   private ResourceLocation profile;
   @SerializedName("CaliberMm")
   @Nullable
   private Double caliberMm;

   public ProjectileInfo() {
   }

   @NotNull
   public final String getItemId() {
      return this.itemId;
   }

   public final void setItemId(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.itemId = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Type")
   public static void getItemId$annotations() {
   }

   @NotNull
   @Override
   public String getId() {
      return this.itemId;
   }

   @Override
   public void setId(@NotNull String id) {
      Intrinsics.checkNotNullParameter(id, "id");
      this.itemId = id;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Data")
   public static void getData$annotations() {
   }

   @Nullable
   public final ResourceLocation getProfile() {
      return this.profile;
   }

   public final void setProfile(@Nullable ResourceLocation var1) {
      this.profile = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Profile")
   public static void getProfile$annotations() {
   }

   @Nullable
   public final Double getCaliberMm() {
      return this.caliberMm;
   }

   public final void setCaliberMm(@Nullable Double var1) {
      this.caliberMm = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("CaliberMm")
   public static void getCaliberMm$annotations() {
   }

   @Override
   public void deserializeFromString(@NotNull String str) {
      Intrinsics.checkNotNullParameter(str, "str");
      this.itemId = str;
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileInfo self, CompositeEncoder output, SerialDescriptor serialDesc) {
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : !Intrinsics.areEqual(self.itemId, "superbwarfare:projectile")) {
         output.encodeStringElement(serialDesc, 0, self.itemId);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.data != null) {
         output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)GsonObjectSerializer.INSTANCE, self.data);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : self.profile != null) {
         output.encodeNullableSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.profile);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.caliberMm != null) {
         output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)DoubleSerializer.INSTANCE, self.caliberMm);
      }
   }

   // $VF: synthetic method
   public ProjectileInfo(
      int seen0, String itemId, JsonObject data, ResourceLocation profile, Double caliberMm, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, ProjectileInfo.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.itemId = "superbwarfare:projectile";
      } else {
         this.itemId = itemId;
      }

      if ((seen0 & 2) == 0) {
         this.data = null;
      } else {
         this.data = data;
      }

      if ((seen0 & 4) == 0) {
         this.profile = null;
      } else {
         this.profile = profile;
      }

      if ((seen0 & 8) == 0) {
         this.caliberMm = null;
      } else {
         this.caliberMm = caliberMm;
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileInfo> {
      @NotNull
      public static final ProjectileInfo.$serializer INSTANCE = new ProjectileInfo.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileInfo value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileInfo.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileInfo deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         JsonObject var7 = null;
         ResourceLocation var8 = null;
         Double var9 = null;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         if (var10.decodeSequentially()) {
            var6 = var10.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = (JsonObject)var10.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var10.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (Double)var10.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)DoubleSerializer.INSTANCE, var9);
            var5 |= 8;
         } else {
            while (var3) {
               int var4 = var10.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var10.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (JsonObject)var10.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (ResourceLocation)var10.decodeNullableSerializableElement(
                        var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8
                     );
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (Double)var10.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)DoubleSerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new ProjectileInfo(var5, var6, var7, var8, var9, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(GsonObjectSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE)
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileInfo)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor("com.atsuishio.superbwarfare.data.gun.ProjectileInfo", INSTANCE, 4);
         var0.addElement("Type", true);
         var0.addElement("Data", true);
         var0.addElement("Profile", true);
         var0.addElement("CaliberMm", true);
         var0.pushClassAnnotation(
            new STOFactory(Reflection.getOrCreateKotlinClass(ProjectileInfo.ProjectileInfoInstanceBuilder.class)) {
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
      public final KSerializer<ProjectileInfo> serializer() {
         return (KSerializer<ProjectileInfo>)ProjectileInfo.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class ProjectileInfoInstanceBuilder implements StringInstanceBuilder<ProjectileInfo> {
      @NotNull
      public static final ProjectileInfo.ProjectileInfoInstanceBuilder INSTANCE = new ProjectileInfo.ProjectileInfoInstanceBuilder();

      private ProjectileInfoInstanceBuilder() {
      }

      @NotNull
      public ProjectileInfo fromString(@NotNull String value) {
         Intrinsics.checkNotNullParameter(value, "value");
         ProjectileInfo var2 = new ProjectileInfo();
         int $i$a$_apply_ProjectileInfo$ProjectileInfoInstanceBuilder$fromString$1 = 0;
         var2.setItemId(value);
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
