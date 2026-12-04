package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleBeltSelection;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class VehicleBeltSelectMessage extends ServerPacketPayload {
   @NotNull
   public static final VehicleBeltSelectMessage.Companion Companion = new VehicleBeltSelectMessage.Companion(null);
   @NotNull
   private final String weapon;
   private final int primary;
   private final int secondary;
   private final boolean save;

   public VehicleBeltSelectMessage(@NotNull String weapon, int primary, int secondary, boolean save) {
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      super();
      this.weapon = weapon;
      this.primary = primary;
      this.secondary = secondary;
      this.save = save;
   }

   @NotNull
   public final String getWeapon() {
      return this.weapon;
   }

   public final int getPrimary() {
      return this.primary;
   }

   public final int getSecondary() {
      return this.secondary;
   }

   public final boolean getSave() {
      return this.save;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      VehicleBeltSelection.select(this.sender($this$handler), this.weapon, this.primary, this.secondary, this.save);
   }

   @NotNull
   public final String component1() {
      return this.weapon;
   }

   public final int component2() {
      return this.primary;
   }

   public final int component3() {
      return this.secondary;
   }

   public final boolean component4() {
      return this.save;
   }

   @NotNull
   public final VehicleBeltSelectMessage copy(@NotNull String weapon, int primary, int secondary, boolean save) {
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      return new VehicleBeltSelectMessage(weapon, primary, secondary, save);
   }

   // $VF: synthetic method
   public static VehicleBeltSelectMessage copy$default(VehicleBeltSelectMessage var0, String var1, int var2, int var3, boolean var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.weapon;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.primary;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.secondary;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.save;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleBeltSelectMessage(weapon=" + this.weapon + ", primary=" + this.primary + ", secondary=" + this.secondary + ", save=" + this.save + ")";
   }

   @Override
   public int hashCode() {
      int result = this.weapon.hashCode();
      result = result * 31 + Integer.hashCode(this.primary);
      result = result * 31 + Integer.hashCode(this.secondary);
      return result * 31 + Boolean.hashCode(this.save);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleBeltSelectMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.weapon, var2.weapon)) {
         return false;
      } else if (this.primary != var2.primary) {
         return false;
      } else {
         return this.secondary != var2.secondary ? false : this.save == var2.save;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(VehicleBeltSelectMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeStringElement(serialDesc, 0, self.weapon);
      output.encodeIntElement(serialDesc, 1, self.primary);
      output.encodeIntElement(serialDesc, 2, self.secondary);
      output.encodeBooleanElement(serialDesc, 3, self.save);
   }

   // $VF: synthetic method
   public VehicleBeltSelectMessage(
      int seen0, String weapon, int primary, int secondary, boolean save, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (15 != (15 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 15, VehicleBeltSelectMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.weapon = weapon;
      this.primary = primary;
      this.secondary = secondary;
      this.save = save;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<VehicleBeltSelectMessage> {
      @NotNull
      public static final VehicleBeltSelectMessage.$serializer INSTANCE = new VehicleBeltSelectMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull VehicleBeltSelectMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         VehicleBeltSelectMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final VehicleBeltSelectMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         int var7 = 0;
         int var8 = 0;
         boolean var9 = false;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         if (var10.decodeSequentially()) {
            var6 = var10.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = var10.decodeIntElement(var2, 1);
            var5 |= 2;
            var8 = var10.decodeIntElement(var2, 2);
            var5 |= 4;
            var9 = var10.decodeBooleanElement(var2, 3);
            var5 |= 8;
         } else {
            while (var3) {
               int var4 = var10.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var10.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var10.decodeIntElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var10.decodeIntElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var10.decodeBooleanElement(var2, 3);
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new VehicleBeltSelectMessage(var5, var6, var7, var8, var9, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (VehicleBeltSelectMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.VehicleBeltSelectMessage", INSTANCE, 4
         );
         var0.addElement("weapon", false);
         var0.addElement("primary", false);
         var0.addElement("secondary", false);
         var0.addElement("save", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleBeltSelectMessage> serializer() {
         return (KSerializer<VehicleBeltSelectMessage>)VehicleBeltSelectMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
