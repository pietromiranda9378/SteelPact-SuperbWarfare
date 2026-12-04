package com.atsuishio.superbwarfare.data.projectile;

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
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class PenetrationCurve {
   @NotNull
   public static final PenetrationCurve.Companion Companion = new PenetrationCurve.Companion(null);
   @NotNull
   private final List<Double> distancesMetres;
   @NotNull
   private final List<Double> penetrationMm;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;
   private static final int MAX_SAMPLES = 32;

   public PenetrationCurve(@NotNull List<Double> distancesMetres, @NotNull List<Double> penetrationMm) {
      Intrinsics.checkNotNullParameter(distancesMetres, "distancesMetres");
      Intrinsics.checkNotNullParameter(penetrationMm, "penetrationMm");
      super();
      this.distancesMetres = distancesMetres;
      this.penetrationMm = penetrationMm;
   }

   // $VF: synthetic method
   public PenetrationCurve(List var1, List var2, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 1) != 0) {
         var1 = CollectionsKt.emptyList();
      }

      if ((var3 & 2) != 0) {
         var2 = CollectionsKt.emptyList();
      }

      this(var1, var2);
   }

   @NotNull
   public final List<Double> getDistancesMetres() {
      return this.distancesMetres;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DistancesMetres")
   public static void getDistancesMetres$annotations() {
   }

   @NotNull
   public final List<Double> getPenetrationMm() {
      return this.penetrationMm;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PenetrationMm")
   public static void getPenetrationMm$annotations() {
   }

   public final boolean isValid() {
      if (!this.distancesMetres.isEmpty() && this.distancesMetres.size() == this.penetrationMm.size() && this.distancesMetres.size() <= 32) {
         double previousDistance = -1.0;
         int index = 0;

         for (int var4 = this.distancesMetres.size(); index < var4; index++) {
            double distance = this.distancesMetres.get(index).doubleValue();
            double penetration = this.penetrationMm.get(index).doubleValue();
            if (Double.isInfinite(distance)
               || Double.isNaN(distance)
               || distance < 0.0
               || distance <= previousDistance
               || Double.isInfinite(penetration)
               || Double.isNaN(penetration)
               || penetration < 0.0) {
               return false;
            }

            previousDistance = distance;
         }

         return true;
      } else {
         return false;
      }
   }

   @Nullable
   public final Double sample(double distanceMetres) {
      if (!this.isValid() || Double.isInfinite(distanceMetres) || Double.isNaN(distanceMetres)) {
         return null;
      } else if (distanceMetres <= ((Number)CollectionsKt.first(this.distancesMetres)).doubleValue()) {
         return (Double)CollectionsKt.first(this.penetrationMm);
      } else {
         int last = CollectionsKt.getLastIndex(this.distancesMetres);
         if (distanceMetres >= this.distancesMetres.get(last).doubleValue()) {
            return this.penetrationMm.get(last);
         } else {
            int index = 1;
            if (index <= last) {
               while (true) {
                  double upperDistance = this.distancesMetres.get(index).doubleValue();
                  if (!(distanceMetres > upperDistance)) {
                     double lowerDistance = this.distancesMetres.get(index - 1).doubleValue();
                     double span = upperDistance - lowerDistance;
                     double fraction = (distanceMetres - lowerDistance) / span;
                     return this.penetrationMm.get(index - 1).doubleValue()
                        + (this.penetrationMm.get(index).doubleValue() - this.penetrationMm.get(index - 1).doubleValue()) * fraction;
                  }

                  if (index == last) {
                     break;
                  }

                  index++;
               }
            }

            return null;
         }
      }
   }

   @NotNull
   public final List<Double> component1() {
      return this.distancesMetres;
   }

   @NotNull
   public final List<Double> component2() {
      return this.penetrationMm;
   }

   @NotNull
   public final PenetrationCurve copy(@NotNull List<Double> distancesMetres, @NotNull List<Double> penetrationMm) {
      Intrinsics.checkNotNullParameter(distancesMetres, "distancesMetres");
      Intrinsics.checkNotNullParameter(penetrationMm, "penetrationMm");
      return new PenetrationCurve(distancesMetres, penetrationMm);
   }

   // $VF: synthetic method
   public static PenetrationCurve copy$default(PenetrationCurve var0, List var1, List var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.distancesMetres;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.penetrationMm;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "PenetrationCurve(distancesMetres=" + this.distancesMetres + ", penetrationMm=" + this.penetrationMm + ")";
   }

   @Override
   public int hashCode() {
      int result = this.distancesMetres.hashCode();
      return result * 31 + this.penetrationMm.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PenetrationCurve var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.distancesMetres, var2.distancesMetres) ? false : Intrinsics.areEqual(this.penetrationMm, var2.penetrationMm);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(PenetrationCurve self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : !Intrinsics.areEqual(self.distancesMetres, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)var3[0], self.distancesMetres);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : !Intrinsics.areEqual(self.penetrationMm, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.penetrationMm);
      }
   }

   // $VF: synthetic method
   public PenetrationCurve(int seen0, List distancesMetres, List penetrationMm, SerializationConstructorMarker serializationConstructorMarker) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, PenetrationCurve.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.distancesMetres = CollectionsKt.emptyList();
      } else {
         this.distancesMetres = distancesMetres;
      }

      if ((seen0 & 2) == 0) {
         this.penetrationMm = CollectionsKt.emptyList();
      } else {
         this.penetrationMm = penetrationMm;
      }
   }

   public PenetrationCurve() {
      this(null, null, 3, null);
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         new ArrayListSerializer((KSerializer)DoubleSerializer.INSTANCE), new ArrayListSerializer((KSerializer)DoubleSerializer.INSTANCE)
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<PenetrationCurve> {
      @NotNull
      public static final PenetrationCurve.$serializer INSTANCE = new PenetrationCurve.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull PenetrationCurve value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         PenetrationCurve.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final PenetrationCurve deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         List var6 = null;
         List var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         KSerializer[] var9 = PenetrationCurve.$childSerializers;
         if (var8.decodeSequentially()) {
            var6 = (List)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)var9[0], var6);
            var5 |= 1;
            var7 = (List)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)var9[1], var7);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (List)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)var9[0], var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (List)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)var9[1], var7);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new PenetrationCurve(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = PenetrationCurve.$childSerializers;
         return new KSerializer[]{var1[0], var1[1]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (PenetrationCurve)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor("com.atsuishio.superbwarfare.data.projectile.PenetrationCurve", INSTANCE, 2);
         var0.addElement("DistancesMetres", true);
         var0.addElement("PenetrationMm", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<PenetrationCurve> serializer() {
         return (KSerializer<PenetrationCurve>)PenetrationCurve.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
