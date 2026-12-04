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
public final class RicochetCurve {
   @NotNull
   public static final RicochetCurve.Companion Companion = new RicochetCurve.Companion(null);
   @NotNull
   private final List<Double> incidenceAnglesDegrees;
   @NotNull
   private final List<Double> probability;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;
   private static final int MAX_SAMPLES = 32;

   public RicochetCurve(@NotNull List<Double> incidenceAnglesDegrees, @NotNull List<Double> probability) {
      Intrinsics.checkNotNullParameter(incidenceAnglesDegrees, "incidenceAnglesDegrees");
      Intrinsics.checkNotNullParameter(probability, "probability");
      super();
      this.incidenceAnglesDegrees = incidenceAnglesDegrees;
      this.probability = probability;
   }

   // $VF: synthetic method
   public RicochetCurve(List var1, List var2, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 1) != 0) {
         var1 = CollectionsKt.emptyList();
      }

      if ((var3 & 2) != 0) {
         var2 = CollectionsKt.emptyList();
      }

      this(var1, var2);
   }

   @NotNull
   public final List<Double> getIncidenceAnglesDegrees() {
      return this.incidenceAnglesDegrees;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("IncidenceAnglesDegrees")
   public static void getIncidenceAnglesDegrees$annotations() {
   }

   @NotNull
   public final List<Double> getProbability() {
      return this.probability;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Probability")
   public static void getProbability$annotations() {
   }

   public final boolean isValid() {
      if (!this.incidenceAnglesDegrees.isEmpty() && this.incidenceAnglesDegrees.size() == this.probability.size() && this.incidenceAnglesDegrees.size() <= 32) {
         double previous = -1.0;
         int index = 0;

         for (int var4 = this.incidenceAnglesDegrees.size(); index < var4; index++) {
            double angle = this.incidenceAnglesDegrees.get(index).doubleValue();
            double chance = this.probability.get(index).doubleValue();
            if (Double.isInfinite(angle)
               || Double.isNaN(angle)
               || angle < 0.0
               || angle > 90.0
               || angle <= previous
               || Double.isInfinite(chance)
               || Double.isNaN(chance)
               || chance < 0.0
               || chance > 1.0) {
               return false;
            }

            previous = angle;
         }

         return true;
      } else {
         return false;
      }
   }

   @Nullable
   public final Double probabilityAtIncidence(double angleDegrees) {
      if (!this.isValid() || Double.isInfinite(angleDegrees) || Double.isNaN(angleDegrees)) {
         return null;
      } else if (angleDegrees <= ((Number)CollectionsKt.first(this.incidenceAnglesDegrees)).doubleValue()) {
         return (Double)CollectionsKt.first(this.probability);
      } else {
         int last = CollectionsKt.getLastIndex(this.incidenceAnglesDegrees);
         if (angleDegrees >= this.incidenceAnglesDegrees.get(last).doubleValue()) {
            return this.probability.get(last);
         } else {
            int index = 1;
            if (index <= last) {
               while (true) {
                  double upperAngle = this.incidenceAnglesDegrees.get(index).doubleValue();
                  if (!(angleDegrees > upperAngle)) {
                     double lowerAngle = this.incidenceAnglesDegrees.get(index - 1).doubleValue();
                     double fraction = (angleDegrees - lowerAngle) / (upperAngle - lowerAngle);
                     return this.probability.get(index - 1).doubleValue()
                        + (this.probability.get(index).doubleValue() - this.probability.get(index - 1).doubleValue()) * fraction;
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
      return this.incidenceAnglesDegrees;
   }

   @NotNull
   public final List<Double> component2() {
      return this.probability;
   }

   @NotNull
   public final RicochetCurve copy(@NotNull List<Double> incidenceAnglesDegrees, @NotNull List<Double> probability) {
      Intrinsics.checkNotNullParameter(incidenceAnglesDegrees, "incidenceAnglesDegrees");
      Intrinsics.checkNotNullParameter(probability, "probability");
      return new RicochetCurve(incidenceAnglesDegrees, probability);
   }

   // $VF: synthetic method
   public static RicochetCurve copy$default(RicochetCurve var0, List var1, List var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.incidenceAnglesDegrees;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.probability;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "RicochetCurve(incidenceAnglesDegrees=" + this.incidenceAnglesDegrees + ", probability=" + this.probability + ")";
   }

   @Override
   public int hashCode() {
      int result = this.incidenceAnglesDegrees.hashCode();
      return result * 31 + this.probability.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RicochetCurve var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.incidenceAnglesDegrees, var2.incidenceAnglesDegrees)
            ? false
            : Intrinsics.areEqual(this.probability, var2.probability);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(RicochetCurve self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : !Intrinsics.areEqual(self.incidenceAnglesDegrees, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)var3[0], self.incidenceAnglesDegrees);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : !Intrinsics.areEqual(self.probability, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.probability);
      }
   }

   // $VF: synthetic method
   public RicochetCurve(int seen0, List incidenceAnglesDegrees, List probability, SerializationConstructorMarker serializationConstructorMarker) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, RicochetCurve.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.incidenceAnglesDegrees = CollectionsKt.emptyList();
      } else {
         this.incidenceAnglesDegrees = incidenceAnglesDegrees;
      }

      if ((seen0 & 2) == 0) {
         this.probability = CollectionsKt.emptyList();
      } else {
         this.probability = probability;
      }
   }

   public RicochetCurve() {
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
      public class $serializer implements GeneratedSerializer<RicochetCurve> {
      @NotNull
      public static final RicochetCurve.$serializer INSTANCE = new RicochetCurve.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull RicochetCurve value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         RicochetCurve.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final RicochetCurve deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         List var6 = null;
         List var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         KSerializer[] var9 = RicochetCurve.$childSerializers;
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
         return new RicochetCurve(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = RicochetCurve.$childSerializers;
         return new KSerializer[]{var1[0], var1[1]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (RicochetCurve)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor("com.atsuishio.superbwarfare.data.projectile.RicochetCurve", INSTANCE, 2);
         var0.addElement("IncidenceAnglesDegrees", true);
         var0.addElement("Probability", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<RicochetCurve> serializer() {
         return (KSerializer<RicochetCurve>)RicochetCurve.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
