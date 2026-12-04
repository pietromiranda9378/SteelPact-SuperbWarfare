package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vector3fSerializer;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@Serializable
public final class ShootMessage extends ServerPacketPayload {
   @NotNull
   public static final ShootMessage.Companion Companion = new ShootMessage.Companion(null);
   private final double spread;
   private final boolean zoom;
   @Nullable
   private final UUID uuid;
   @Nullable
   private final Vector3f targetPos;

   public ShootMessage(double spread, boolean zoom, @Nullable UUID uuid, @Nullable Vector3f targetPos) {
      this.spread = spread;
      this.zoom = zoom;
      this.uuid = uuid;
      this.targetPos = targetPos;
   }

   public final double getSpread() {
      return this.spread;
   }

   public final boolean getZoom() {
      return this.zoom;
   }

   @Nullable
   public final UUID getUuid() {
      return this.uuid;
   }

   @Nullable
   public final Vector3f getTargetPos() {
      return this.targetPos;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = player.getMainHandItem();
      if (stack.getItem() instanceof GunItem) {
         if (!Double.isNaN(this.spread)) {
            double clampedSpread = RangesKt.coerceIn(this.spread, 0.0, 64.0);
            if (this.targetPos == null) {
               GunData.Companion var10000 = GunData.Companion;
               Intrinsics.checkNotNull(stack);
               GunData.Companion.from$default(var10000, stack, null, 2, null).shoot((Entity)player, clampedSpread, this.zoom, this.uuid);
            } else {
               GunData.Companion var6 = GunData.Companion;
               Intrinsics.checkNotNull(stack);
               GunData.Companion.from$default(var6, stack, null, 2, null)
                  .shoot((Entity)player, clampedSpread, this.zoom, this.uuid, VectorToolKt.toVec3(this.targetPos));
            }
         }
      }
   }

   public final double component1() {
      return this.spread;
   }

   public final boolean component2() {
      return this.zoom;
   }

   @Nullable
   public final UUID component3() {
      return this.uuid;
   }

   @Nullable
   public final Vector3f component4() {
      return this.targetPos;
   }

   @NotNull
   public final ShootMessage copy(double spread, boolean zoom, @Nullable UUID uuid, @Nullable Vector3f targetPos) {
      return new ShootMessage(spread, zoom, uuid, targetPos);
   }

   // $VF: synthetic method
   public static ShootMessage copy$default(ShootMessage var0, double var1, boolean var3, UUID var4, Vector3f var5, int var6, Object var7) {
      if ((var6 & 1) != 0) {
         var1 = var0.spread;
      }

      if ((var6 & 2) != 0) {
         var3 = var0.zoom;
      }

      if ((var6 & 4) != 0) {
         var4 = var0.uuid;
      }

      if ((var6 & 8) != 0) {
         var5 = var0.targetPos;
      }

      return var0.copy(var1, var3, var4, var5);
   }

   @NotNull
   @Override
   public String toString() {
      return "ShootMessage(spread=" + this.spread + ", zoom=" + this.zoom + ", uuid=" + this.uuid + ", targetPos=" + this.targetPos + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.spread);
      result = result * 31 + Boolean.hashCode(this.zoom);
      result = result * 31 + (this.uuid == null ? 0 : this.uuid.hashCode());
      return result * 31 + (this.targetPos == null ? 0 : this.targetPos.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ShootMessage var2)) {
         return false;
      } else if (Double.compare(this.spread, var2.spread) != 0) {
         return false;
      } else if (this.zoom != var2.zoom) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.uuid, var2.uuid) ? false : Intrinsics.areEqual(this.targetPos, var2.targetPos);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ShootMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeDoubleElement(serialDesc, 0, self.spread);
      output.encodeBooleanElement(serialDesc, 1, self.zoom);
      output.encodeNullableSerializableElement(serialDesc, 2, (SerializationStrategy)UUIDSerializer.INSTANCE, self.uuid);
      output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)Vector3fSerializer.INSTANCE, self.targetPos);
   }

   // $VF: synthetic method
   public ShootMessage(int seen0, double spread, boolean zoom, UUID uuid, Vector3f targetPos, SerializationConstructorMarker serializationConstructorMarker) {
      if (15 != (15 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 15, ShootMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.spread = spread;
      this.zoom = zoom;
      this.uuid = uuid;
      this.targetPos = targetPos;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ShootMessage> {
      @NotNull
      public static final ShootMessage.$serializer INSTANCE = new ShootMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ShootMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ShootMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ShootMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         double var6 = 0.0;
         boolean var8 = false;
         UUID var9 = null;
         Vector3f var10 = null;
         CompositeDecoder var11 = decoder.beginStructure(var2);
         if (var11.decodeSequentially()) {
            var6 = var11.decodeDoubleElement(var2, 0);
            var5 |= 1;
            var8 = var11.decodeBooleanElement(var2, 1);
            var5 |= 2;
            var9 = (UUID)var11.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)UUIDSerializer.INSTANCE, var9);
            var5 |= 4;
            var10 = (Vector3f)var11.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var10);
            var5 |= 8;
         } else {
            while (var3) {
               int var4 = var11.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var11.decodeDoubleElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var8 = var11.decodeBooleanElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var9 = (UUID)var11.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)UUIDSerializer.INSTANCE, var9);
                     var5 |= 4;
                     break;
                  case 3:
                     var10 = (Vector3f)var11.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var10);
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var11.endStructure(var2);
         return new ShootMessage(var5, var6, var8, var9, var10, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            DoubleSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(UUIDSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(Vector3fSerializer.INSTANCE)
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ShootMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.ShootMessage", INSTANCE, 4
         );
         var0.addElement("spread", false);
         var0.addElement("zoom", false);
         var0.addElement("uuid", false);
         var0.addElement("targetPos", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ShootMessage> serializer() {
         return (KSerializer<ShootMessage>)ShootMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
