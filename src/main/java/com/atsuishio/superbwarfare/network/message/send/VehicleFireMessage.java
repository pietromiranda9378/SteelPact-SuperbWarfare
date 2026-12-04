package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vector3fSerializer;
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
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@Serializable
public final class VehicleFireMessage extends ServerPacketPayload {
   @NotNull
   public static final VehicleFireMessage.Companion Companion = new VehicleFireMessage.Companion(null);
   @Nullable
   private final UUID uuid;
   @Nullable
   private final Vector3f targetPos;
   private final boolean held;

   public VehicleFireMessage(@Nullable UUID uuid, @Nullable Vector3f targetPos, boolean held) {
      this.uuid = uuid;
      this.targetPos = targetPos;
      this.held = held;
   }

   // $VF: synthetic method
   public VehicleFireMessage(UUID var1, Vector3f var2, boolean var3, int var4, DefaultConstructorMarker var5) {
      if ((var4 & 4) != 0) {
         var3 = true;
      }

      this(var1, var2, var3);
   }

   @Nullable
   public final UUID getUuid() {
      return this.uuid;
   }

   @Nullable
   public final Vector3f getTargetPos() {
      return this.targetPos;
   }

   public final boolean getHeld() {
      return this.held;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      Entity var5 = player.getVehicle();
      VehicleEntity var10000 = var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null;
      if ((var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null) != null) {
         VehicleEntity vehicle = var10000;
         Vec3 var8;
         if (this.targetPos != null) {
            Vector3f p0 = this.targetPos;
            int $i$a$_let_VehicleFireMessage$handler$target$1 = 0;
            var8 = new Vec3(p0);
         } else {
            var8 = null;
         }

         Vec3 target = var8;
         vehicle.updateScheduledWeaponTrigger((LivingEntity)player, this.held, this.uuid, target);
      }
   }

   @Nullable
   public final UUID component1() {
      return this.uuid;
   }

   @Nullable
   public final Vector3f component2() {
      return this.targetPos;
   }

   public final boolean component3() {
      return this.held;
   }

   @NotNull
   public final VehicleFireMessage copy(@Nullable UUID uuid, @Nullable Vector3f targetPos, boolean held) {
      return new VehicleFireMessage(uuid, targetPos, held);
   }

   // $VF: synthetic method
   public static VehicleFireMessage copy$default(VehicleFireMessage var0, UUID var1, Vector3f var2, boolean var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.uuid;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.targetPos;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.held;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleFireMessage(uuid=" + this.uuid + ", targetPos=" + this.targetPos + ", held=" + this.held + ")";
   }

   @Override
   public int hashCode() {
      int result = this.uuid == null ? 0 : this.uuid.hashCode();
      result = result * 31 + (this.targetPos == null ? 0 : this.targetPos.hashCode());
      return result * 31 + Boolean.hashCode(this.held);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleFireMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.uuid, var2.uuid)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.targetPos, var2.targetPos) ? false : this.held == var2.held;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(VehicleFireMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeNullableSerializableElement(serialDesc, 0, (SerializationStrategy)UUIDSerializer.INSTANCE, self.uuid);
      output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)Vector3fSerializer.INSTANCE, self.targetPos);
      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : !self.held) {
         output.encodeBooleanElement(serialDesc, 2, self.held);
      }
   }

   // $VF: synthetic method
   public VehicleFireMessage(int seen0, UUID uuid, Vector3f targetPos, boolean held, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, VehicleFireMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.uuid = uuid;
      this.targetPos = targetPos;
      if ((seen0 & 4) == 0) {
         this.held = true;
      } else {
         this.held = held;
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<VehicleFireMessage> {
      @NotNull
      public static final VehicleFireMessage.$serializer INSTANCE = new VehicleFireMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull VehicleFireMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         VehicleFireMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final VehicleFireMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         UUID var6 = null;
         Vector3f var7 = null;
         boolean var8 = false;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         if (var9.decodeSequentially()) {
            var6 = (UUID)var9.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (Vector3f)var9.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var7);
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
                     var6 = (UUID)var9.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Vector3f)var9.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var7);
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
         return new VehicleFireMessage(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(UUIDSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(Vector3fSerializer.INSTANCE),
            BooleanSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (VehicleFireMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.VehicleFireMessage", INSTANCE, 3
         );
         var0.addElement("uuid", false);
         var0.addElement("targetPos", false);
         var0.addElement("held", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleFireMessage> serializer() {
         return (KSerializer<VehicleFireMessage>)VehicleFireMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
