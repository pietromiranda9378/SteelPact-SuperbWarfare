package com.atsuishio.superbwarfare.data.projectile;

import com.atsuishio.superbwarfare.serialization.kserializer.GsonObjectSerializer;
import com.google.gson.JsonObject;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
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
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectileModelScale {
   @NotNull
   public static final ProjectileModelScale.Companion Companion = new ProjectileModelScale.Companion(null);
   @NotNull
   private final String type;
   private final float lengthScale;
   private final float diameterScale;
   @Nullable
   private final String visualProfile;
   @NotNull
   private final JsonObject extensions;
   public static final float MAX_SCALE = 4.0F;
   @NotNull
   private static final Regex RESOURCE_ID = new Regex("[a-z0-9_.-]+:[a-z0-9_./-]+");

   public ProjectileModelScale(@NotNull String type, float lengthScale, float diameterScale, @Nullable String visualProfile, @NotNull JsonObject extensions) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(extensions, "extensions");
      super();
      this.type = type;
      this.lengthScale = lengthScale;
      this.diameterScale = diameterScale;
      this.visualProfile = visualProfile;
      this.extensions = extensions;
      CharSequence var6 = this.type;
      if (!RESOURCE_ID.matches(var6)) {
         int $i$a$_require_ProjectileModelScale$5 = 0;
         String var15 = "Type must be an entity type id";
         throw new IllegalArgumentException(var15.toString());
      } else if (!Companion.valid(this.lengthScale) || !Companion.valid(this.diameterScale)) {
         int $i$a$_require_ProjectileModelScale$6 = 0;
         String var13 = "scales must be finite and in (0, 4.0]";
         throw new IllegalArgumentException(var13.toString());
      } else {
         boolean var10000;
         label39: {
            if (this.visualProfile != null) {
               var6 = this.visualProfile;
               if (!RESOURCE_ID.matches(var6)) {
                  var10000 = false;
                  break label39;
               }
            }

            var10000 = true;
         }

         if (!var10000) {
            int $i$a$_require_ProjectileModelScale$7 = 0;
            String var11 = "VisualProfile must be a resource id";
            throw new IllegalArgumentException(var11.toString());
         } else if (this.visualProfile == null && this.extensions.size() != 0) {
            int $i$a$_require_ProjectileModelScale$8 = 0;
            String var9 = "Extensions need a VisualProfile";
            throw new IllegalArgumentException(var9.toString());
         }
      }
   }

   // $VF: synthetic method
   public ProjectileModelScale(String var1, float var2, float var3, String var4, JsonObject var5, int var6, DefaultConstructorMarker var7) {
      if ((var6 & 2) != 0) {
         var2 = 1.0F;
      }

      if ((var6 & 4) != 0) {
         var3 = 1.0F;
      }

      if ((var6 & 8) != 0) {
         var4 = null;
      }

      if ((var6 & 16) != 0) {
         var5 = new JsonObject();
      }

      this(var1, var2, var3, var4, var5);
   }

   @NotNull
   public final String getType() {
      return this.type;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Type")
   public static void getType$annotations() {
   }

   public final float getLengthScale() {
      return this.lengthScale;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("LengthScale")
   public static void getLengthScale$annotations() {
   }

   public final float getDiameterScale() {
      return this.diameterScale;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DiameterScale")
   public static void getDiameterScale$annotations() {
   }

   @Nullable
   public final String getVisualProfile() {
      return this.visualProfile;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("VisualProfile")
   public static void getVisualProfile$annotations() {
   }

   @NotNull
   public final JsonObject getExtensions() {
      return this.extensions;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Extensions")
   public static void getExtensions$annotations() {
   }

   @NotNull
   public final String component1() {
      return this.type;
   }

   public final float component2() {
      return this.lengthScale;
   }

   public final float component3() {
      return this.diameterScale;
   }

   @Nullable
   public final String component4() {
      return this.visualProfile;
   }

   @NotNull
   public final JsonObject component5() {
      return this.extensions;
   }

   @NotNull
   public final ProjectileModelScale copy(
      @NotNull String type, float lengthScale, float diameterScale, @Nullable String visualProfile, @NotNull JsonObject extensions
   ) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(extensions, "extensions");
      return new ProjectileModelScale(type, lengthScale, diameterScale, visualProfile, extensions);
   }

   // $VF: synthetic method
   public static ProjectileModelScale copy$default(
      ProjectileModelScale var0, String var1, float var2, float var3, String var4, JsonObject var5, int var6, Object var7
   ) {
      if ((var6 & 1) != 0) {
         var1 = var0.type;
      }

      if ((var6 & 2) != 0) {
         var2 = var0.lengthScale;
      }

      if ((var6 & 4) != 0) {
         var3 = var0.diameterScale;
      }

      if ((var6 & 8) != 0) {
         var4 = var0.visualProfile;
      }

      if ((var6 & 16) != 0) {
         var5 = var0.extensions;
      }

      return var0.copy(var1, var2, var3, var4, var5);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileModelScale(type="
         + this.type
         + ", lengthScale="
         + this.lengthScale
         + ", diameterScale="
         + this.diameterScale
         + ", visualProfile="
         + this.visualProfile
         + ", extensions="
         + this.extensions
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.type.hashCode();
      result = result * 31 + Float.hashCode(this.lengthScale);
      result = result * 31 + Float.hashCode(this.diameterScale);
      result = result * 31 + (this.visualProfile == null ? 0 : this.visualProfile.hashCode());
      return result * 31 + this.extensions.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileModelScale var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.type, var2.type)) {
         return false;
      } else if (Float.compare(this.lengthScale, var2.lengthScale) != 0) {
         return false;
      } else if (Float.compare(this.diameterScale, var2.diameterScale) != 0) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.visualProfile, var2.visualProfile) ? false : Intrinsics.areEqual(this.extensions, var2.extensions);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileModelScale self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeStringElement(serialDesc, 0, self.type);
      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : Float.compare(self.lengthScale, 1.0F) != 0) {
         output.encodeFloatElement(serialDesc, 1, self.lengthScale);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : Float.compare(self.diameterScale, 1.0F) != 0) {
         output.encodeFloatElement(serialDesc, 2, self.diameterScale);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.visualProfile != null) {
         output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)StringSerializer.INSTANCE, self.visualProfile);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : !Intrinsics.areEqual(self.extensions, new JsonObject())) {
         output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)GsonObjectSerializer.INSTANCE, self.extensions);
      }
   }

   // $VF: synthetic method
   public ProjectileModelScale(
      int seen0,
      String type,
      float lengthScale,
      float diameterScale,
      String visualProfile,
      JsonObject extensions,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, ProjectileModelScale.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.type = type;
      if ((seen0 & 2) == 0) {
         this.lengthScale = 1.0F;
      } else {
         this.lengthScale = lengthScale;
      }

      if ((seen0 & 4) == 0) {
         this.diameterScale = 1.0F;
      } else {
         this.diameterScale = diameterScale;
      }

      if ((seen0 & 8) == 0) {
         this.visualProfile = null;
      } else {
         this.visualProfile = visualProfile;
      }

      if ((seen0 & 16) == 0) {
         this.extensions = new JsonObject();
      } else {
         this.extensions = extensions;
      }

      CharSequence var8 = this.type;
      if (!RESOURCE_ID.matches(var8)) {
         int $i$a$_require_ProjectileModelScale$5 = 0;
         String var17 = "Type must be an entity type id";
         throw new IllegalArgumentException(var17.toString());
      } else if (!Companion.valid(this.lengthScale) || !Companion.valid(this.diameterScale)) {
         int $i$a$_require_ProjectileModelScale$6 = 0;
         String var15 = "scales must be finite and in (0, 4.0]";
         throw new IllegalArgumentException(var15.toString());
      } else {
         boolean var10000;
         label61: {
            if (this.visualProfile != null) {
               var8 = this.visualProfile;
               if (!RESOURCE_ID.matches(var8)) {
                  var10000 = false;
                  break label61;
               }
            }

            var10000 = true;
         }

         if (!var10000) {
            int $i$a$_require_ProjectileModelScale$7 = 0;
            String var13 = "VisualProfile must be a resource id";
            throw new IllegalArgumentException(var13.toString());
         } else if (this.visualProfile == null && this.extensions.size() != 0) {
            int $i$a$_require_ProjectileModelScale$8 = 0;
            String var11 = "Extensions need a VisualProfile";
            throw new IllegalArgumentException(var11.toString());
         }
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileModelScale> {
      @NotNull
      public static final ProjectileModelScale.$serializer INSTANCE = new ProjectileModelScale.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileModelScale value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileModelScale.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileModelScale deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         float var7 = 0.0F;
         float var8 = 0.0F;
         String var9 = null;
         JsonObject var10 = null;
         CompositeDecoder var11 = decoder.beginStructure(var2);
         if (var11.decodeSequentially()) {
            var6 = var11.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = var11.decodeFloatElement(var2, 1);
            var5 |= 2;
            var8 = var11.decodeFloatElement(var2, 2);
            var5 |= 4;
            var9 = (String)var11.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)StringSerializer.INSTANCE, var9);
            var5 |= 8;
            var10 = (JsonObject)var11.decodeSerializableElement(var2, 4, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var10);
            var5 |= 16;
         } else {
            while (var3) {
               int var4 = var11.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var11.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var11.decodeFloatElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var11.decodeFloatElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (String)var11.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)StringSerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (JsonObject)var11.decodeSerializableElement(var2, 4, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var10);
                     var5 |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var11.endStructure(var2);
         return new ProjectileModelScale(var5, var6, var7, var8, var9, var10, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE),
            GsonObjectSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileModelScale)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.projectile.ProjectileModelScale", INSTANCE, 5
         );
         var0.addElement("Type", false);
         var0.addElement("LengthScale", true);
         var0.addElement("DiameterScale", true);
         var0.addElement("VisualProfile", true);
         var0.addElement("Extensions", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      private final boolean valid(float value) {
         return !Float.isInfinite(value) && !Float.isNaN(value) && value > 0.0F && value <= 4.0F;
      }

      @NotNull
      public final KSerializer<ProjectileModelScale> serializer() {
         return (KSerializer<ProjectileModelScale>)ProjectileModelScale.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
