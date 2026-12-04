package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.TagSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import java.util.List;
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
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class EntitySyncMessage extends ClientPacketPayload {
   @NotNull
   public static final EntitySyncMessage.Companion Companion = new EntitySyncMessage.Companion(null);
   @NotNull
   private final ResourceLocation dim;
   @NotNull
   private final List<EntitySyncMessage.SyncedEntity> list;
   private final boolean friendly;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public EntitySyncMessage(@NotNull ResourceLocation dim, @NotNull List<EntitySyncMessage.SyncedEntity> list, boolean friendly) {
      Intrinsics.checkNotNullParameter(dim, "dim");
      Intrinsics.checkNotNullParameter(list, "list");
      super();
      this.dim = dim;
      this.list = list;
      this.friendly = friendly;
   }

   @NotNull
   public final ResourceLocation getDim() {
      return this.dim;
   }

   @NotNull
   public final List<EntitySyncMessage.SyncedEntity> getList() {
      return this.list;
   }

   public final boolean getFriendly() {
      return this.friendly;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientSyncedEntityHandler.INSTANCE.sync(this.dim, this.list, this.friendly);
   }

   @NotNull
   public final ResourceLocation component1() {
      return this.dim;
   }

   @NotNull
   public final List<EntitySyncMessage.SyncedEntity> component2() {
      return this.list;
   }

   public final boolean component3() {
      return this.friendly;
   }

   @NotNull
   public final EntitySyncMessage copy(@NotNull ResourceLocation dim, @NotNull List<EntitySyncMessage.SyncedEntity> list, boolean friendly) {
      Intrinsics.checkNotNullParameter(dim, "dim");
      Intrinsics.checkNotNullParameter(list, "list");
      return new EntitySyncMessage(dim, list, friendly);
   }

   // $VF: synthetic method
   public static EntitySyncMessage copy$default(EntitySyncMessage var0, ResourceLocation var1, List var2, boolean var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.dim;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.list;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.friendly;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "EntitySyncMessage(dim=" + this.dim + ", list=" + this.list + ", friendly=" + this.friendly + ")";
   }

   @Override
   public int hashCode() {
      int result = this.dim.hashCode();
      result = result * 31 + this.list.hashCode();
      return result * 31 + Boolean.hashCode(this.friendly);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EntitySyncMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dim, var2.dim)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.list, var2.list) ? false : this.friendly == var2.friendly;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(EntitySyncMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dim);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.list);
      output.encodeBooleanElement(serialDesc, 2, self.friendly);
   }

   // $VF: synthetic method
   public EntitySyncMessage(int seen0, ResourceLocation dim, List list, boolean friendly, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, EntitySyncMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.dim = dim;
      this.list = list;
      this.friendly = friendly;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, new ArrayListSerializer((KSerializer)EntitySyncMessage.SyncedEntity.$serializer.INSTANCE), null};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<EntitySyncMessage> {
      @NotNull
      public static final EntitySyncMessage.$serializer INSTANCE = new EntitySyncMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull EntitySyncMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         EntitySyncMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final EntitySyncMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         ResourceLocation var6 = null;
         List var7 = null;
         boolean var8 = false;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         KSerializer[] var10 = EntitySyncMessage.$childSerializers;
         if (var9.decodeSequentially()) {
            var6 = (ResourceLocation)var9.decodeSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (List)var9.decodeSerializableElement(var2, 1, (DeserializationStrategy)var10[1], var7);
            var5 |= 2;
            var8 = var9.decodeBooleanElement(var2, 2);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var9.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (ResourceLocation)var9.decodeSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (List)var9.decodeSerializableElement(var2, 1, (DeserializationStrategy)var10[1], var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var9.decodeBooleanElement(var2, 2);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var9.endStructure(var2);
         return new EntitySyncMessage(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = EntitySyncMessage.$childSerializers;
         return new KSerializer[]{ResourceLocationSerializer.INSTANCE, var1[1], BooleanSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (EntitySyncMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage", INSTANCE, 3
         );
         var0.addElement("dim", false);
         var0.addElement("list", false);
         var0.addElement("friendly", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<EntitySyncMessage> serializer() {
         return (KSerializer<EntitySyncMessage>)EntitySyncMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   @Serializable
      public static final class SyncedEntity {
      @NotNull
      public static final EntitySyncMessage.SyncedEntity.Companion Companion = new EntitySyncMessage.SyncedEntity.Companion(null);
      private final int id;
      @NotNull
      private final ResourceLocation type;
      @NotNull
      private final Vec3 pos;
      @NotNull
      private final Vec3 motion;
      @NotNull
      private final Tag tag;

      public SyncedEntity(int id, @NotNull ResourceLocation type, @NotNull Vec3 pos, @NotNull Vec3 motion, @NotNull Tag tag) {
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(motion, "motion");
         Intrinsics.checkNotNullParameter(tag, "tag");
         super();
         this.id = id;
         this.type = type;
         this.pos = pos;
         this.motion = motion;
         this.tag = tag;
      }

      public final int getId() {
         return this.id;
      }

      @NotNull
      public final ResourceLocation getType() {
         return this.type;
      }

      @NotNull
      public final Vec3 getPos() {
         return this.pos;
      }

      @NotNull
      public final Vec3 getMotion() {
         return this.motion;
      }

      @NotNull
      public final Tag getTag() {
         return this.tag;
      }

      public final int component1() {
         return this.id;
      }

      @NotNull
      public final ResourceLocation component2() {
         return this.type;
      }

      @NotNull
      public final Vec3 component3() {
         return this.pos;
      }

      @NotNull
      public final Vec3 component4() {
         return this.motion;
      }

      @NotNull
      public final Tag component5() {
         return this.tag;
      }

      @NotNull
      public final EntitySyncMessage.SyncedEntity copy(int id, @NotNull ResourceLocation type, @NotNull Vec3 pos, @NotNull Vec3 motion, @NotNull Tag tag) {
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(motion, "motion");
         Intrinsics.checkNotNullParameter(tag, "tag");
         return new EntitySyncMessage.SyncedEntity(id, type, pos, motion, tag);
      }

      // $VF: synthetic method
      public static EntitySyncMessage.SyncedEntity copy$default(
         EntitySyncMessage.SyncedEntity var0, int var1, ResourceLocation var2, Vec3 var3, Vec3 var4, Tag var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.type;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.pos;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.motion;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.tag;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "SyncedEntity(id=" + this.id + ", type=" + this.type + ", pos=" + this.pos + ", motion=" + this.motion + ", tag=" + this.tag + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.id);
         result = result * 31 + this.type.hashCode();
         result = result * 31 + this.pos.hashCode();
         result = result * 31 + this.motion.hashCode();
         return result * 31 + this.tag.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EntitySyncMessage.SyncedEntity var2)) {
            return false;
         } else if (this.id != var2.id) {
            return false;
         } else if (!Intrinsics.areEqual(this.type, var2.type)) {
            return false;
         } else if (!Intrinsics.areEqual(this.pos, var2.pos)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.motion, var2.motion) ? false : Intrinsics.areEqual(this.tag, var2.tag);
         }
      }

      // $VF: synthetic method
      @JvmStatic
      public static final void write$Self$superbwarfare(EntitySyncMessage.SyncedEntity self, CompositeEncoder output, SerialDescriptor serialDesc) {
         output.encodeIntElement(serialDesc, 0, self.id);
         output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.type);
         output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)Vec3Serializer.INSTANCE, self.pos);
         output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)Vec3Serializer.INSTANCE, self.motion);
         output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)TagSerializer.INSTANCE, self.tag);
      }

      // $VF: synthetic method
      public SyncedEntity(
         int seen0, int id, ResourceLocation type, Vec3 pos, Vec3 motion, Tag tag, SerializationConstructorMarker serializationConstructorMarker
      ) {
         if (31 != (31 & seen0)) {
            PluginExceptionsKt.throwMissingFieldException(seen0, 31, EntitySyncMessage.SyncedEntity.$serializer.INSTANCE.getDescriptor());
         }

         super();
         this.id = id;
         this.type = type;
         this.pos = pos;
         this.motion = motion;
         this.tag = tag;
      }

      /** @deprecated */
      // $VF: synthetic class
      @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
            public class $serializer implements GeneratedSerializer<EntitySyncMessage.SyncedEntity> {
         @NotNull
         public static final EntitySyncMessage.SyncedEntity.$serializer INSTANCE = new EntitySyncMessage.SyncedEntity.$serializer();
         @NotNull
         private static final SerialDescriptor descriptor;

         private $serializer() {
         }

         public final void serialize(@NotNull Encoder encoder, @NotNull EntitySyncMessage.SyncedEntity value) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            Intrinsics.checkNotNullParameter(value, "value");
            SerialDescriptor var3 = descriptor;
            CompositeEncoder var4 = encoder.beginStructure(var3);
            EntitySyncMessage.SyncedEntity.write$Self$superbwarfare(value, var4, var3);
            var4.endStructure(var3);
         }

         @NotNull
         public final EntitySyncMessage.SyncedEntity deserialize(@NotNull Decoder decoder) {
            Intrinsics.checkNotNullParameter(decoder, "decoder");
            SerialDescriptor var2 = descriptor;
            boolean var3 = true;
            int var5 = 0;
            int var6 = 0;
            ResourceLocation var7 = null;
            Vec3 var8 = null;
            Vec3 var9 = null;
            Tag var10 = null;
            CompositeDecoder var11 = decoder.beginStructure(var2);
            if (var11.decodeSequentially()) {
               var6 = var11.decodeIntElement(var2, 0);
               var5 |= 1;
               var7 = (ResourceLocation)var11.decodeSerializableElement(var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7);
               var5 |= 2;
               var8 = (Vec3)var11.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
               var5 |= 4;
               var9 = (Vec3)var11.decodeSerializableElement(var2, 3, (DeserializationStrategy)Vec3Serializer.INSTANCE, var9);
               var5 |= 8;
               var10 = (Tag)var11.decodeSerializableElement(var2, 4, (DeserializationStrategy)TagSerializer.INSTANCE, var10);
               var5 |= 16;
            } else {
               while (var3) {
                  int var4 = var11.decodeElementIndex(var2);
                  switch (var4) {
                     case -1:
                        var3 = false;
                        break;
                     case 0:
                        var6 = var11.decodeIntElement(var2, 0);
                        var5 |= 1;
                        break;
                     case 1:
                        var7 = (ResourceLocation)var11.decodeSerializableElement(var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7);
                        var5 |= 2;
                        break;
                     case 2:
                        var8 = (Vec3)var11.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
                        var5 |= 4;
                        break;
                     case 3:
                        var9 = (Vec3)var11.decodeSerializableElement(var2, 3, (DeserializationStrategy)Vec3Serializer.INSTANCE, var9);
                        var5 |= 8;
                        break;
                     case 4:
                        var10 = (Tag)var11.decodeSerializableElement(var2, 4, (DeserializationStrategy)TagSerializer.INSTANCE, var10);
                        var5 |= 16;
                        break;
                     default:
                        throw new UnknownFieldException(var4);
                  }
               }
            }

            var11.endStructure(var2);
            return new EntitySyncMessage.SyncedEntity(var5, var6, var7, var8, var9, var10, null);
         }

         @NotNull
         public final SerialDescriptor getDescriptor() {
            return descriptor;
         }

         @NotNull
         public final KSerializer<?>[] childSerializers() {
            return new KSerializer[]{
               IntSerializer.INSTANCE, ResourceLocationSerializer.INSTANCE, Vec3Serializer.INSTANCE, Vec3Serializer.INSTANCE, TagSerializer.INSTANCE
            };
         }

         @NotNull
         public KSerializer<?>[] typeParametersSerializers() {
            return DefaultImpls.typeParametersSerializers(this);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public void serialize(Encoder encoder, Object value) {
            this.serialize(encoder, (EntitySyncMessage.SyncedEntity)value);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object deserialize(Decoder decoder) {
            return this.deserialize(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
               "com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage.SyncedEntity", INSTANCE, 5
            );
            var0.addElement("id", false);
            var0.addElement("type", false);
            var0.addElement("pos", false);
            var0.addElement("motion", false);
            var0.addElement("tag", false);
            descriptor = (SerialDescriptor)var0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<EntitySyncMessage.SyncedEntity> serializer() {
            return (KSerializer<EntitySyncMessage.SyncedEntity>)EntitySyncMessage.SyncedEntity.$serializer.INSTANCE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }
}
