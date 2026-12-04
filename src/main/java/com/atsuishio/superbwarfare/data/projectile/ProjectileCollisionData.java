package com.atsuishio.superbwarfare.data.projectile;

import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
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
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectileCollisionData {
   @NotNull
   public static final ProjectileCollisionData.Companion Companion = new ProjectileCollisionData.Companion(null);
   private float width;
   private float height;

   public ProjectileCollisionData(float width, float height) {
      this.width = width;
      this.height = height;
   }

   // $VF: synthetic method
   public ProjectileCollisionData(float var1, float var2, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 1) != 0) {
         var1 = 0.0F;
      }

      if ((var3 & 2) != 0) {
         var2 = 0.0F;
      }

      this(var1, var2);
   }

   public final float getWidth() {
      return this.width;
   }

   public final void setWidth(float var1) {
      this.width = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Width")
   public static void getWidth$annotations() {
   }

   public final float getHeight() {
      return this.height;
   }

   public final void setHeight(float var1) {
      this.height = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Height")
   public static void getHeight$annotations() {
   }

   public final float component1() {
      return this.width;
   }

   public final float component2() {
      return this.height;
   }

   @NotNull
   public final ProjectileCollisionData copy(float width, float height) {
      return new ProjectileCollisionData(width, height);
   }

   // $VF: synthetic method
   public static ProjectileCollisionData copy$default(ProjectileCollisionData var0, float var1, float var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.width;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.height;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileCollisionData(width=" + this.width + ", height=" + this.height + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.width);
      return result * 31 + Float.hashCode(this.height);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileCollisionData var2)) {
         return false;
      } else {
         return Float.compare(this.width, var2.width) != 0 ? false : Float.compare(this.height, var2.height) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileCollisionData self, CompositeEncoder output, SerialDescriptor serialDesc) {
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : Float.compare(self.width, 0.0F) != 0) {
         output.encodeFloatElement(serialDesc, 0, self.width);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : Float.compare(self.height, 0.0F) != 0) {
         output.encodeFloatElement(serialDesc, 1, self.height);
      }
   }

   // $VF: synthetic method
   public ProjectileCollisionData(int seen0, float width, float height, SerializationConstructorMarker serializationConstructorMarker) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, ProjectileCollisionData.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.width = 0.0F;
      } else {
         this.width = width;
      }

      if ((seen0 & 2) == 0) {
         this.height = 0.0F;
      } else {
         this.height = height;
      }
   }

   public ProjectileCollisionData() {
      this(0.0F, 0.0F, 3, null);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileCollisionData> {
      @NotNull
      public static final ProjectileCollisionData.$serializer INSTANCE = new ProjectileCollisionData.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileCollisionData value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileCollisionData.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileCollisionData deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         float var6 = 0.0F;
         float var7 = 0.0F;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeFloatElement(var2, 0);
            var5 |= 1;
            var7 = var8.decodeFloatElement(var2, 1);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeFloatElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var8.decodeFloatElement(var2, 1);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new ProjectileCollisionData(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{FloatSerializer.INSTANCE, FloatSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileCollisionData)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.projectile.ProjectileCollisionData", INSTANCE, 2
         );
         var0.addElement("Width", true);
         var0.addElement("Height", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectileCollisionData> serializer() {
         return (KSerializer<ProjectileCollisionData>)ProjectileCollisionData.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
