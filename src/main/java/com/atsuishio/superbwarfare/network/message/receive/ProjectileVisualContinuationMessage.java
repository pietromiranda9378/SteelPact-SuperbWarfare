package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.ClientProjectileVisuals;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectileVisualContinuationMessage extends ClientPacketPayload {
   @NotNull
   public static final ProjectileVisualContinuationMessage.Companion Companion = new ProjectileVisualContinuationMessage.Companion(null);
   private final int nativeId;
   @NotNull
   private final UUID id;
   private final int flight;

   public ProjectileVisualContinuationMessage(int nativeId, @NotNull UUID id, int flight) {
      Intrinsics.checkNotNullParameter(id, "id");
      super();
      this.nativeId = nativeId;
      this.id = id;
      this.flight = flight;
      int var4 = this.flight;
      if (1 <= var4 ? var4 >= 24002 : true) {
         String var5 = "Failed requirement.";
         throw new IllegalArgumentException(var5.toString());
      }
   }

   public final int getNativeId() {
      return this.nativeId;
   }

   @NotNull
   public final UUID getId() {
      return this.id;
   }

   public final int getFlight() {
      return this.flight;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientProjectileVisuals.INSTANCE.transfer$superbwarfare(this);
   }

   public final int component1() {
      return this.nativeId;
   }

   @NotNull
   public final UUID component2() {
      return this.id;
   }

   public final int component3() {
      return this.flight;
   }

   @NotNull
   public final ProjectileVisualContinuationMessage copy(int nativeId, @NotNull UUID id, int flight) {
      Intrinsics.checkNotNullParameter(id, "id");
      return new ProjectileVisualContinuationMessage(nativeId, id, flight);
   }

   // $VF: synthetic method
   public static ProjectileVisualContinuationMessage copy$default(
      ProjectileVisualContinuationMessage var0, int var1, UUID var2, int var3, int var4, Object var5
   ) {
      if ((var4 & 1) != 0) {
         var1 = var0.nativeId;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.id;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.flight;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileVisualContinuationMessage(nativeId=" + this.nativeId + ", id=" + this.id + ", flight=" + this.flight + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.nativeId);
      result = result * 31 + this.id.hashCode();
      return result * 31 + Integer.hashCode(this.flight);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileVisualContinuationMessage var2)) {
         return false;
      } else if (this.nativeId != var2.nativeId) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.id, var2.id) ? false : this.flight == var2.flight;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileVisualContinuationMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.nativeId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.id);
      output.encodeIntElement(serialDesc, 2, self.flight);
   }

   // $VF: synthetic method
   public ProjectileVisualContinuationMessage(int seen0, int nativeId, UUID id, int flight, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, ProjectileVisualContinuationMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.nativeId = nativeId;
      this.id = id;
      this.flight = flight;
      int var6 = this.flight;
      if (1 <= var6 ? var6 >= 24002 : true) {
         String var7 = "Failed requirement.";
         throw new IllegalArgumentException(var7.toString());
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileVisualContinuationMessage> {
      @NotNull
      public static final ProjectileVisualContinuationMessage.$serializer INSTANCE = new ProjectileVisualContinuationMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileVisualContinuationMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileVisualContinuationMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileVisualContinuationMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         UUID var7 = null;
         int var8 = 0;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         if (var9.decodeSequentially()) {
            var6 = var9.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (UUID)var9.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = var9.decodeIntElement(var2, 2);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var9.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var9.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (UUID)var9.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var9.decodeIntElement(var2, 2);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var9.endStructure(var2);
         return new ProjectileVisualContinuationMessage(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, UUIDSerializer.INSTANCE, IntSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileVisualContinuationMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ProjectileVisualContinuationMessage", INSTANCE, 3
         );
         var0.addElement("nativeId", false);
         var0.addElement("id", false);
         var0.addElement("flight", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectileVisualContinuationMessage> serializer() {
         return (KSerializer<ProjectileVisualContinuationMessage>)ProjectileVisualContinuationMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
