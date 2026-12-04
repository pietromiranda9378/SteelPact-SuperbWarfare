package com.atsuishio.superbwarfare.data.vehicle.subdata;

import java.util.List;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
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
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class AircraftDamageSurface {
   @NotNull
   public static final AircraftDamageSurface.Companion Companion = new AircraftDamageSurface.Companion(null);
   @NotNull
   private String id = "";
   @NotNull
   private String kind = "WING";
   @NotNull
   private List<AircraftTerrainBox> sections = CollectionsKt.emptyList();
   @Nullable
   private String mount;
   @Nullable
   private List<String> carriers;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public AircraftDamageSurface() {
   }

   @NotNull
   public final String getId() {
      return this.id;
   }

   public final void setId(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.id = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Id")
   public static void getId$annotations() {
   }

   @NotNull
   public final String getKind() {
      return this.kind;
   }

   public final void setKind(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.kind = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Kind")
   public static void getKind$annotations() {
   }

   @NotNull
   public final List<AircraftTerrainBox> getSections() {
      return this.sections;
   }

   public final void setSections(@NotNull List<AircraftTerrainBox> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.sections = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Sections")
   public static void getSections$annotations() {
   }

   @Nullable
   public final String getMount() {
      return this.mount;
   }

   public final void setMount(@Nullable String var1) {
      this.mount = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Mount")
   public static void getMount$annotations() {
   }

   @Nullable
   public final List<String> getCarriers() {
      return this.carriers;
   }

   public final void setCarriers(@Nullable List<String> var1) {
      this.carriers = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Carriers")
   public static void getCarriers$annotations() {
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AircraftDamageSurface self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : !Intrinsics.areEqual(self.id, "")) {
         output.encodeStringElement(serialDesc, 0, self.id);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : !Intrinsics.areEqual(self.kind, "WING")) {
         output.encodeStringElement(serialDesc, 1, self.kind);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : !Intrinsics.areEqual(self.sections, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)var3[2], self.sections);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.mount != null) {
         output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)StringSerializer.INSTANCE, self.mount);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : self.carriers != null) {
         output.encodeNullableSerializableElement(serialDesc, 4, (SerializationStrategy)var3[4], self.carriers);
      }
   }

   // $VF: synthetic method
   public AircraftDamageSurface(
      int seen0, String id, String kind, List sections, String mount, List carriers, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, AircraftDamageSurface.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.id = "";
      } else {
         this.id = id;
      }

      if ((seen0 & 2) == 0) {
         this.kind = "WING";
      } else {
         this.kind = kind;
      }

      if ((seen0 & 4) == 0) {
         this.sections = CollectionsKt.emptyList();
      } else {
         this.sections = sections;
      }

      if ((seen0 & 8) == 0) {
         this.mount = null;
      } else {
         this.mount = mount;
      }

      if ((seen0 & 16) == 0) {
         this.carriers = null;
      } else {
         this.carriers = carriers;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null,
         null,
         new ArrayListSerializer((KSerializer)AircraftTerrainBox.$serializer.INSTANCE),
         null,
         new ArrayListSerializer((KSerializer)StringSerializer.INSTANCE)
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AircraftDamageSurface> {
      @NotNull
      public static final AircraftDamageSurface.$serializer INSTANCE = new AircraftDamageSurface.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AircraftDamageSurface value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AircraftDamageSurface.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AircraftDamageSurface deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         List var8 = null;
         String var9 = null;
         List var10 = null;
         CompositeDecoder var11 = decoder.beginStructure(var2);
         KSerializer[] var12 = AircraftDamageSurface.$childSerializers;
         if (var11.decodeSequentially()) {
            var6 = var11.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = var11.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = (List)var11.decodeSerializableElement(var2, 2, (DeserializationStrategy)var12[2], var8);
            var5 |= 4;
            var9 = (String)var11.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)StringSerializer.INSTANCE, var9);
            var5 |= 8;
            var10 = (List)var11.decodeNullableSerializableElement(var2, 4, (DeserializationStrategy)var12[4], var10);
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
                     var7 = var11.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (List)var11.decodeSerializableElement(var2, 2, (DeserializationStrategy)var12[2], var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (String)var11.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)StringSerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (List)var11.decodeNullableSerializableElement(var2, 4, (DeserializationStrategy)var12[4], var10);
                     var5 |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var11.endStructure(var2);
         return new AircraftDamageSurface(var5, var6, var7, var8, var9, var10, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = AircraftDamageSurface.$childSerializers;
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            var1[2],
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(var1[4])
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AircraftDamageSurface)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface", INSTANCE, 5
         );
         var0.addElement("Id", true);
         var0.addElement("Kind", true);
         var0.addElement("Sections", true);
         var0.addElement("Mount", true);
         var0.addElement("Carriers", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AircraftDamageSurface> serializer() {
         return (KSerializer<AircraftDamageSurface>)AircraftDamageSurface.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
