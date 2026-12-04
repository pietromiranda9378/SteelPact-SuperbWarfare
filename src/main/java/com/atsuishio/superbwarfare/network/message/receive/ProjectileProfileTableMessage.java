package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfileTable;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.TagSerializer;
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
import net.minecraft.nbt.Tag;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectileProfileTableMessage extends ClientPacketPayload {
   @NotNull
   public static final ProjectileProfileTableMessage.Companion Companion = new ProjectileProfileTableMessage.Companion(null);
   private final int handle;
   @NotNull
   private final Tag snapshot;

   public ProjectileProfileTableMessage(int handle, @NotNull Tag snapshot) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      super();
      this.handle = handle;
      this.snapshot = snapshot;
      if (this.handle <= 0) {
         String var3 = "Failed requirement.";
         throw new IllegalArgumentException(var3.toString());
      }
   }

   public final int getHandle() {
      return this.handle;
   }

   @NotNull
   public final Tag getSnapshot() {
      return this.snapshot;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ProjectileProfileTable.receive(this.handle, this.snapshot);
   }

   public final int component1() {
      return this.handle;
   }

   @NotNull
   public final Tag component2() {
      return this.snapshot;
   }

   @NotNull
   public final ProjectileProfileTableMessage copy(int handle, @NotNull Tag snapshot) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      return new ProjectileProfileTableMessage(handle, snapshot);
   }

   // $VF: synthetic method
   public static ProjectileProfileTableMessage copy$default(ProjectileProfileTableMessage var0, int var1, Tag var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.handle;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.snapshot;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileProfileTableMessage(handle=" + this.handle + ", snapshot=" + this.snapshot + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.handle);
      return result * 31 + this.snapshot.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileProfileTableMessage var2)) {
         return false;
      } else {
         return this.handle != var2.handle ? false : Intrinsics.areEqual(this.snapshot, var2.snapshot);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileProfileTableMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.handle);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)TagSerializer.INSTANCE, self.snapshot);
   }

   // $VF: synthetic method
   public ProjectileProfileTableMessage(int seen0, int handle, Tag snapshot, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, ProjectileProfileTableMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.handle = handle;
      this.snapshot = snapshot;
      if (this.handle <= 0) {
         String var5 = "Failed requirement.";
         throw new IllegalArgumentException(var5.toString());
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileProfileTableMessage> {
      @NotNull
      public static final ProjectileProfileTableMessage.$serializer INSTANCE = new ProjectileProfileTableMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileProfileTableMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileProfileTableMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileProfileTableMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         Tag var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (Tag)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)TagSerializer.INSTANCE, var7);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Tag)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)TagSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new ProjectileProfileTableMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, TagSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileProfileTableMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ProjectileProfileTableMessage", INSTANCE, 2
         );
         var0.addElement("handle", false);
         var0.addElement("snapshot", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectileProfileTableMessage> serializer() {
         return (KSerializer<ProjectileProfileTableMessage>)ProjectileProfileTableMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
