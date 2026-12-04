package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.particle.SonicBoomClient;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class SonicBoomMessage extends ClientPacketPayload {
   @NotNull
   public static final SonicBoomMessage.Companion Companion = new SonicBoomMessage.Companion(null);
   @NotNull
   private final Vec3 position;
   @NotNull
   private final Vec3 forward;
   private final float size;
   @NotNull
   private final List<SonicParticleBurst> nativeBursts;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public SonicBoomMessage(@NotNull Vec3 position, @NotNull Vec3 forward, float size, @NotNull List<SonicParticleBurst> nativeBursts) {
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(forward, "forward");
      Intrinsics.checkNotNullParameter(nativeBursts, "nativeBursts");
      super();
      this.position = position;
      this.forward = forward;
      this.size = size;
      this.nativeBursts = nativeBursts;
   }

   // $VF: synthetic method
   public SonicBoomMessage(Vec3 var1, Vec3 var2, float var3, List var4, int var5, DefaultConstructorMarker var6) {
      if ((var5 & 8) != 0) {
         var4 = CollectionsKt.emptyList();
      }

      this(var1, var2, var3, var4);
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   @NotNull
   public final Vec3 getForward() {
      return this.forward;
   }

   public final float getSize() {
      return this.size;
   }

   @NotNull
   public final List<SonicParticleBurst> getNativeBursts() {
      return this.nativeBursts;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      double $this$any$iv = this.position.lengthSqr();
      if (!Double.isInfinite($this$any$iv) && !Double.isNaN($this$any$iv)) {
         $this$any$iv = this.forward.lengthSqr();
         if (!Double.isInfinite($this$any$iv) && !Double.isNaN($this$any$iv)) {
            float var11 = this.size;
            if (1.0F <= var11 ? var11 <= 12.0F : false) {
               if (!this.nativeBursts.isEmpty()) {
                  if (this.nativeBursts.size() > 64) {
                     return;
                  }

                  var $this$any$ivx = this.nativeBursts;
                  int $i$f$any = 0;
                  boolean var10000;
                  if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                     var10000 = false;
                  } else {
                     label107: {
                        for (Object element$iv : $this$any$ivx) {
                           SonicParticleBurst it = (SonicParticleBurst)element$iv;
                           int $i$a$-any-SonicBoomMessage$handler$1 = 0;
                           if (!it.valid(this.position)) {
                              var10000 = true;
                              break label107;
                           }
                        }

                        var10000 = false;
                     }
                  }

                  if (var10000) {
                     return;
                  }

                  Iterable var13 = this.nativeBursts;
                  $i$f$any = 0;

                  for (Object var16 : var13) {
                     SonicParticleBurst var17 = (SonicParticleBurst)var16;
                     int $i$a$-sumOfInt-SonicBoomMessage$handler$2 = 0;
                     int var9 = Math.max(1, var17.getCount());
                     $i$f$any += var9;
                  }

                  if ($i$f$any > 512) {
                     return;
                  }

                  SonicBoomClient.INSTANCE.emitNative(this.nativeBursts);
               } else {
                  SonicBoomClient.INSTANCE.emit(this.position, this.forward, this.size);
               }

               return;
            }
         }
      }
   }

   @NotNull
   public final Vec3 component1() {
      return this.position;
   }

   @NotNull
   public final Vec3 component2() {
      return this.forward;
   }

   public final float component3() {
      return this.size;
   }

   @NotNull
   public final List<SonicParticleBurst> component4() {
      return this.nativeBursts;
   }

   @NotNull
   public final SonicBoomMessage copy(@NotNull Vec3 position, @NotNull Vec3 forward, float size, @NotNull List<SonicParticleBurst> nativeBursts) {
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(forward, "forward");
      Intrinsics.checkNotNullParameter(nativeBursts, "nativeBursts");
      return new SonicBoomMessage(position, forward, size, nativeBursts);
   }

   // $VF: synthetic method
   public static SonicBoomMessage copy$default(SonicBoomMessage var0, Vec3 var1, Vec3 var2, float var3, List var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.position;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.forward;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.size;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.nativeBursts;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "SonicBoomMessage(position=" + this.position + ", forward=" + this.forward + ", size=" + this.size + ", nativeBursts=" + this.nativeBursts + ")";
   }

   @Override
   public int hashCode() {
      int result = this.position.hashCode();
      result = result * 31 + this.forward.hashCode();
      result = result * 31 + Float.hashCode(this.size);
      return result * 31 + this.nativeBursts.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SonicBoomMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else if (!Intrinsics.areEqual(this.forward, var2.forward)) {
         return false;
      } else {
         return Float.compare(this.size, var2.size) != 0 ? false : Intrinsics.areEqual(this.nativeBursts, var2.nativeBursts);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SonicBoomMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)Vec3Serializer.INSTANCE, self.position);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)Vec3Serializer.INSTANCE, self.forward);
      output.encodeFloatElement(serialDesc, 2, self.size);
      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : !Intrinsics.areEqual(self.nativeBursts, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)var3[3], self.nativeBursts);
      }
   }

   // $VF: synthetic method
   public SonicBoomMessage(int seen0, Vec3 position, Vec3 forward, float size, List nativeBursts, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, SonicBoomMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.position = position;
      this.forward = forward;
      this.size = size;
      if ((seen0 & 8) == 0) {
         this.nativeBursts = CollectionsKt.emptyList();
      } else {
         this.nativeBursts = nativeBursts;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, null, null, new ArrayListSerializer((KSerializer)SonicParticleBurst.$serializer.INSTANCE)};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<SonicBoomMessage> {
      @NotNull
      public static final SonicBoomMessage.$serializer INSTANCE = new SonicBoomMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SonicBoomMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SonicBoomMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SonicBoomMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         Vec3 var6 = null;
         Vec3 var7 = null;
         float var8 = 0.0F;
         List var9 = null;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         KSerializer[] var11 = SonicBoomMessage.$childSerializers;
         if (var10.decodeSequentially()) {
            var6 = (Vec3)var10.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vec3Serializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (Vec3)var10.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
            var5 |= 2;
            var8 = var10.decodeFloatElement(var2, 2);
            var5 |= 4;
            var9 = (List)var10.decodeSerializableElement(var2, 3, (DeserializationStrategy)var11[3], var9);
            var5 |= 8;
         } else {
            while (var3) {
               int var4 = var10.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (Vec3)var10.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vec3Serializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Vec3)var10.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var10.decodeFloatElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (List)var10.decodeSerializableElement(var2, 3, (DeserializationStrategy)var11[3], var9);
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new SonicBoomMessage(var5, var6, var7, var8, var9, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = SonicBoomMessage.$childSerializers;
         return new KSerializer[]{Vec3Serializer.INSTANCE, Vec3Serializer.INSTANCE, FloatSerializer.INSTANCE, var1[3]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (SonicBoomMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.SonicBoomMessage", INSTANCE, 4
         );
         var0.addElement("position", false);
         var0.addElement("forward", false);
         var0.addElement("size", false);
         var0.addElement("nativeBursts", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SonicBoomMessage> serializer() {
         return (KSerializer<SonicBoomMessage>)SonicBoomMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
