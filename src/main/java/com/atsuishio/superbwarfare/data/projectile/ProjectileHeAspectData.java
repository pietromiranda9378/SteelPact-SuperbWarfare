package com.atsuishio.superbwarfare.data.projectile;

import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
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
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectileHeAspectData {
   @NotNull
   public static final ProjectileHeAspectData.Companion Companion = new ProjectileHeAspectData.Companion(null);
   @Nullable
   private Double penetrationMm;
   @Nullable
   private Integer hullDamage;
   @Nullable
   private Integer moduleDamage;

   public ProjectileHeAspectData(@Nullable Double penetrationMm, @Nullable Integer hullDamage, @Nullable Integer moduleDamage) {
      this.penetrationMm = penetrationMm;
      this.hullDamage = hullDamage;
      this.moduleDamage = moduleDamage;
   }

   // $VF: synthetic method
   public ProjectileHeAspectData(Double var1, Integer var2, Integer var3, int var4, DefaultConstructorMarker var5) {
      if ((var4 & 1) != 0) {
         var1 = null;
      }

      if ((var4 & 2) != 0) {
         var2 = null;
      }

      if ((var4 & 4) != 0) {
         var3 = null;
      }

      this(var1, var2, var3);
   }

   @Nullable
   public final Double getPenetrationMm() {
      return this.penetrationMm;
   }

   public final void setPenetrationMm(@Nullable Double var1) {
      this.penetrationMm = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PenetrationMm")
   public static void getPenetrationMm$annotations() {
   }

   @Nullable
   public final Integer getHullDamage() {
      return this.hullDamage;
   }

   public final void setHullDamage(@Nullable Integer var1) {
      this.hullDamage = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HullDamage")
   public static void getHullDamage$annotations() {
   }

   @Nullable
   public final Integer getModuleDamage() {
      return this.moduleDamage;
   }

   public final void setModuleDamage(@Nullable Integer var1) {
      this.moduleDamage = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ModuleDamage")
   public static void getModuleDamage$annotations() {
   }

   @Nullable
   public final Double component1() {
      return this.penetrationMm;
   }

   @Nullable
   public final Integer component2() {
      return this.hullDamage;
   }

   @Nullable
   public final Integer component3() {
      return this.moduleDamage;
   }

   @NotNull
   public final ProjectileHeAspectData copy(@Nullable Double penetrationMm, @Nullable Integer hullDamage, @Nullable Integer moduleDamage) {
      return new ProjectileHeAspectData(penetrationMm, hullDamage, moduleDamage);
   }

   // $VF: synthetic method
   public static ProjectileHeAspectData copy$default(ProjectileHeAspectData var0, Double var1, Integer var2, Integer var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.penetrationMm;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.hullDamage;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.moduleDamage;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileHeAspectData(penetrationMm=" + this.penetrationMm + ", hullDamage=" + this.hullDamage + ", moduleDamage=" + this.moduleDamage + ")";
   }

   @Override
   public int hashCode() {
      int result = this.penetrationMm == null ? 0 : this.penetrationMm.hashCode();
      result = result * 31 + (this.hullDamage == null ? 0 : this.hullDamage.hashCode());
      return result * 31 + (this.moduleDamage == null ? 0 : this.moduleDamage.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileHeAspectData var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.penetrationMm, var2.penetrationMm)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.hullDamage, var2.hullDamage) ? false : Intrinsics.areEqual(this.moduleDamage, var2.moduleDamage);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileHeAspectData self, CompositeEncoder output, SerialDescriptor serialDesc) {
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : self.penetrationMm != null) {
         output.encodeNullableSerializableElement(serialDesc, 0, (SerializationStrategy)DoubleSerializer.INSTANCE, self.penetrationMm);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.hullDamage != null) {
         output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)IntSerializer.INSTANCE, self.hullDamage);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : self.moduleDamage != null) {
         output.encodeNullableSerializableElement(serialDesc, 2, (SerializationStrategy)IntSerializer.INSTANCE, self.moduleDamage);
      }
   }

   // $VF: synthetic method
   public ProjectileHeAspectData(
      int seen0, Double penetrationMm, Integer hullDamage, Integer moduleDamage, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, ProjectileHeAspectData.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.penetrationMm = null;
      } else {
         this.penetrationMm = penetrationMm;
      }

      if ((seen0 & 2) == 0) {
         this.hullDamage = null;
      } else {
         this.hullDamage = hullDamage;
      }

      if ((seen0 & 4) == 0) {
         this.moduleDamage = null;
      } else {
         this.moduleDamage = moduleDamage;
      }
   }

   public ProjectileHeAspectData() {
      this(null, null, null, 7, null);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileHeAspectData> {
      @NotNull
      public static final ProjectileHeAspectData.$serializer INSTANCE = new ProjectileHeAspectData.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileHeAspectData value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileHeAspectData.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileHeAspectData deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         Double var6 = null;
         Integer var7 = null;
         Integer var8 = null;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         if (var9.decodeSequentially()) {
            var6 = (Double)var9.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)DoubleSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (Integer)var9.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)IntSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (Integer)var9.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)IntSerializer.INSTANCE, var8);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var9.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (Double)var9.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)DoubleSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Integer)var9.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)IntSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (Integer)var9.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)IntSerializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var9.endStructure(var2);
         return new ProjectileHeAspectData(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)IntSerializer.INSTANCE)
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileHeAspectData)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.projectile.ProjectileHeAspectData", INSTANCE, 3
         );
         var0.addElement("PenetrationMm", true);
         var0.addElement("HullDamage", true);
         var0.addElement("ModuleDamage", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectileHeAspectData> serializer() {
         return (KSerializer<ProjectileHeAspectData>)ProjectileHeAspectData.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
