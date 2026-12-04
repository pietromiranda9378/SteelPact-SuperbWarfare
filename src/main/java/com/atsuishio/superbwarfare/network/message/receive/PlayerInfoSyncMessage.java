package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class PlayerInfoSyncMessage extends ClientPacketPayload {
   @NotNull
   public static final PlayerInfoSyncMessage.Companion Companion = new PlayerInfoSyncMessage.Companion(null);
   @NotNull
   private final ResourceLocation dim;
   @NotNull
   private final List<PlayerInfoSyncMessage.SyncedPlayerInfo> list;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public PlayerInfoSyncMessage(@NotNull ResourceLocation dim, @NotNull List<PlayerInfoSyncMessage.SyncedPlayerInfo> list) {
      Intrinsics.checkNotNullParameter(dim, "dim");
      Intrinsics.checkNotNullParameter(list, "list");
      super();
      this.dim = dim;
      this.list = list;
   }

   @NotNull
   public final ResourceLocation getDim() {
      return this.dim;
   }

   @NotNull
   public final List<PlayerInfoSyncMessage.SyncedPlayerInfo> getList() {
      return this.list;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientSyncedEntityHandler.INSTANCE.syncPlayerInfo(this.dim, this.list);
   }

   @NotNull
   public final ResourceLocation component1() {
      return this.dim;
   }

   @NotNull
   public final List<PlayerInfoSyncMessage.SyncedPlayerInfo> component2() {
      return this.list;
   }

   @NotNull
   public final PlayerInfoSyncMessage copy(@NotNull ResourceLocation dim, @NotNull List<PlayerInfoSyncMessage.SyncedPlayerInfo> list) {
      Intrinsics.checkNotNullParameter(dim, "dim");
      Intrinsics.checkNotNullParameter(list, "list");
      return new PlayerInfoSyncMessage(dim, list);
   }

   // $VF: synthetic method
   public static PlayerInfoSyncMessage copy$default(PlayerInfoSyncMessage var0, ResourceLocation var1, List var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.dim;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.list;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "PlayerInfoSyncMessage(dim=" + this.dim + ", list=" + this.list + ")";
   }

   @Override
   public int hashCode() {
      int result = this.dim.hashCode();
      return result * 31 + this.list.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PlayerInfoSyncMessage var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.dim, var2.dim) ? false : Intrinsics.areEqual(this.list, var2.list);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(PlayerInfoSyncMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dim);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.list);
   }

   // $VF: synthetic method
   public PlayerInfoSyncMessage(int seen0, ResourceLocation dim, List list, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, PlayerInfoSyncMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.dim = dim;
      this.list = list;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, new ArrayListSerializer((KSerializer)PlayerInfoSyncMessage.SyncedPlayerInfo.$serializer.INSTANCE)};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<PlayerInfoSyncMessage> {
      @NotNull
      public static final PlayerInfoSyncMessage.$serializer INSTANCE = new PlayerInfoSyncMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull PlayerInfoSyncMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         PlayerInfoSyncMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final PlayerInfoSyncMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         ResourceLocation var6 = null;
         List var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         KSerializer[] var9 = PlayerInfoSyncMessage.$childSerializers;
         if (var8.decodeSequentially()) {
            var6 = (ResourceLocation)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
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
                     var6 = (ResourceLocation)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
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
         return new PlayerInfoSyncMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = PlayerInfoSyncMessage.$childSerializers;
         return new KSerializer[]{ResourceLocationSerializer.INSTANCE, var1[1]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (PlayerInfoSyncMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage", INSTANCE, 2
         );
         var0.addElement("dim", false);
         var0.addElement("list", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<PlayerInfoSyncMessage> serializer() {
         return (KSerializer<PlayerInfoSyncMessage>)PlayerInfoSyncMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   @Serializable
      public static final class SyncedPlayerInfo {
      @NotNull
      public static final PlayerInfoSyncMessage.SyncedPlayerInfo.Companion Companion = new PlayerInfoSyncMessage.SyncedPlayerInfo.Companion(null);
      @NotNull
      private final UUID uuid;
      @NotNull
      private final Vec3 pos;
      @NotNull
      private final String name;
      private final boolean onVehicle;
      private final boolean isDriver;

      public SyncedPlayerInfo(@NotNull UUID uuid, @NotNull Vec3 pos, @NotNull String name, boolean onVehicle, boolean isDriver) {
         Intrinsics.checkNotNullParameter(uuid, "uuid");
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(name, "name");
         super();
         this.uuid = uuid;
         this.pos = pos;
         this.name = name;
         this.onVehicle = onVehicle;
         this.isDriver = isDriver;
      }

      @NotNull
      public final UUID getUuid() {
         return this.uuid;
      }

      @NotNull
      public final Vec3 getPos() {
         return this.pos;
      }

      @NotNull
      public final String getName() {
         return this.name;
      }

      public final boolean getOnVehicle() {
         return this.onVehicle;
      }

      public final boolean isDriver() {
         return this.isDriver;
      }

      @NotNull
      public final UUID component1() {
         return this.uuid;
      }

      @NotNull
      public final Vec3 component2() {
         return this.pos;
      }

      @NotNull
      public final String component3() {
         return this.name;
      }

      public final boolean component4() {
         return this.onVehicle;
      }

      public final boolean component5() {
         return this.isDriver;
      }

      @NotNull
      public final PlayerInfoSyncMessage.SyncedPlayerInfo copy(@NotNull UUID uuid, @NotNull Vec3 pos, @NotNull String name, boolean onVehicle, boolean isDriver) {
         Intrinsics.checkNotNullParameter(uuid, "uuid");
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(name, "name");
         return new PlayerInfoSyncMessage.SyncedPlayerInfo(uuid, pos, name, onVehicle, isDriver);
      }

      // $VF: synthetic method
      public static PlayerInfoSyncMessage.SyncedPlayerInfo copy$default(
         PlayerInfoSyncMessage.SyncedPlayerInfo var0, UUID var1, Vec3 var2, String var3, boolean var4, boolean var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.uuid;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.pos;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.name;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.onVehicle;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.isDriver;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "SyncedPlayerInfo(uuid="
            + this.uuid
            + ", pos="
            + this.pos
            + ", name="
            + this.name
            + ", onVehicle="
            + this.onVehicle
            + ", isDriver="
            + this.isDriver
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.uuid.hashCode();
         result = result * 31 + this.pos.hashCode();
         result = result * 31 + this.name.hashCode();
         result = result * 31 + Boolean.hashCode(this.onVehicle);
         return result * 31 + Boolean.hashCode(this.isDriver);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlayerInfoSyncMessage.SyncedPlayerInfo var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.uuid, var2.uuid)) {
            return false;
         } else if (!Intrinsics.areEqual(this.pos, var2.pos)) {
            return false;
         } else if (!Intrinsics.areEqual(this.name, var2.name)) {
            return false;
         } else {
            return this.onVehicle != var2.onVehicle ? false : this.isDriver == var2.isDriver;
         }
      }

      // $VF: synthetic method
      @JvmStatic
      public static final void write$Self$superbwarfare(PlayerInfoSyncMessage.SyncedPlayerInfo self, CompositeEncoder output, SerialDescriptor serialDesc) {
         output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)UUIDSerializer.INSTANCE, self.uuid);
         output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)Vec3Serializer.INSTANCE, self.pos);
         output.encodeStringElement(serialDesc, 2, self.name);
         output.encodeBooleanElement(serialDesc, 3, self.onVehicle);
         output.encodeBooleanElement(serialDesc, 4, self.isDriver);
      }

      // $VF: synthetic method
      public SyncedPlayerInfo(
         int seen0, UUID uuid, Vec3 pos, String name, boolean onVehicle, boolean isDriver, SerializationConstructorMarker serializationConstructorMarker
      ) {
         if (31 != (31 & seen0)) {
            PluginExceptionsKt.throwMissingFieldException(seen0, 31, PlayerInfoSyncMessage.SyncedPlayerInfo.$serializer.INSTANCE.getDescriptor());
         }

         super();
         this.uuid = uuid;
         this.pos = pos;
         this.name = name;
         this.onVehicle = onVehicle;
         this.isDriver = isDriver;
      }

      /** @deprecated */
      // $VF: synthetic class
      @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
            public class $serializer implements GeneratedSerializer<PlayerInfoSyncMessage.SyncedPlayerInfo> {
         @NotNull
         public static final PlayerInfoSyncMessage.SyncedPlayerInfo.$serializer INSTANCE = new PlayerInfoSyncMessage.SyncedPlayerInfo.$serializer();
         @NotNull
         private static final SerialDescriptor descriptor;

         private $serializer() {
         }

         public final void serialize(@NotNull Encoder encoder, @NotNull PlayerInfoSyncMessage.SyncedPlayerInfo value) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            Intrinsics.checkNotNullParameter(value, "value");
            SerialDescriptor var3 = descriptor;
            CompositeEncoder var4 = encoder.beginStructure(var3);
            PlayerInfoSyncMessage.SyncedPlayerInfo.write$Self$superbwarfare(value, var4, var3);
            var4.endStructure(var3);
         }

         @NotNull
         public final PlayerInfoSyncMessage.SyncedPlayerInfo deserialize(@NotNull Decoder decoder) {
            Intrinsics.checkNotNullParameter(decoder, "decoder");
            SerialDescriptor var2 = descriptor;
            boolean var3 = true;
            int var5 = 0;
            UUID var6 = null;
            Vec3 var7 = null;
            String var8 = null;
            boolean var9 = false;
            boolean var10 = false;
            CompositeDecoder var11 = decoder.beginStructure(var2);
            if (var11.decodeSequentially()) {
               var6 = (UUID)var11.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
               var5 |= 1;
               var7 = (Vec3)var11.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
               var5 |= 2;
               var8 = var11.decodeStringElement(var2, 2);
               var5 |= 4;
               var9 = var11.decodeBooleanElement(var2, 3);
               var5 |= 8;
               var10 = var11.decodeBooleanElement(var2, 4);
               var5 |= 16;
            } else {
               while (var3) {
                  int var4 = var11.decodeElementIndex(var2);
                  switch (var4) {
                     case -1:
                        var3 = false;
                        break;
                     case 0:
                        var6 = (UUID)var11.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
                        var5 |= 1;
                        break;
                     case 1:
                        var7 = (Vec3)var11.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
                        var5 |= 2;
                        break;
                     case 2:
                        var8 = var11.decodeStringElement(var2, 2);
                        var5 |= 4;
                        break;
                     case 3:
                        var9 = var11.decodeBooleanElement(var2, 3);
                        var5 |= 8;
                        break;
                     case 4:
                        var10 = var11.decodeBooleanElement(var2, 4);
                        var5 |= 16;
                        break;
                     default:
                        throw new UnknownFieldException(var4);
                  }
               }
            }

            var11.endStructure(var2);
            return new PlayerInfoSyncMessage.SyncedPlayerInfo(var5, var6, var7, var8, var9, var10, null);
         }

         @NotNull
         public final SerialDescriptor getDescriptor() {
            return descriptor;
         }

         @NotNull
         public final KSerializer<?>[] childSerializers() {
            return new KSerializer[]{
               UUIDSerializer.INSTANCE, Vec3Serializer.INSTANCE, StringSerializer.INSTANCE, BooleanSerializer.INSTANCE, BooleanSerializer.INSTANCE
            };
         }

         @NotNull
         public KSerializer<?>[] typeParametersSerializers() {
            return DefaultImpls.typeParametersSerializers(this);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public void serialize(Encoder encoder, Object value) {
            this.serialize(encoder, (PlayerInfoSyncMessage.SyncedPlayerInfo)value);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object deserialize(Decoder decoder) {
            return this.deserialize(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
               "com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage.SyncedPlayerInfo", INSTANCE, 5
            );
            var0.addElement("uuid", false);
            var0.addElement("pos", false);
            var0.addElement("name", false);
            var0.addElement("onVehicle", false);
            var0.addElement("isDriver", false);
            descriptor = (SerialDescriptor)var0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<PlayerInfoSyncMessage.SyncedPlayerInfo> serializer() {
            return (KSerializer<PlayerInfoSyncMessage.SyncedPlayerInfo>)PlayerInfoSyncMessage.SyncedPlayerInfo.$serializer.INSTANCE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }
}
