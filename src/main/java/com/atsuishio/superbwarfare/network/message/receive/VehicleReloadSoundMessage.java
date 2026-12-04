package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.sound.VehicleReloadSounds;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class VehicleReloadSoundMessage extends ClientPacketPayload {
   @NotNull
   public static final VehicleReloadSoundMessage.Companion Companion = new VehicleReloadSoundMessage.Companion(null);
   @NotNull
   private final UUID cycleId;
   @NotNull
   private final ResourceLocation dimension;
   private final int vehicleId;
   @NotNull
   private final UUID vehicleUuid;
   @NotNull
   private final String weaponIdentity;
   private final int reloadRevision;
   @NotNull
   private final ResourceLocation soundEvent;
   private final int remainingTicks;
   private final boolean localOnly;
   private final boolean stop;

   public VehicleReloadSoundMessage(
      @NotNull UUID cycleId,
      @NotNull ResourceLocation dimension,
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull String weaponIdentity,
      int reloadRevision,
      @NotNull ResourceLocation soundEvent,
      int remainingTicks,
      boolean localOnly,
      boolean stop
   ) {
      Intrinsics.checkNotNullParameter(cycleId, "cycleId");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(weaponIdentity, "weaponIdentity");
      Intrinsics.checkNotNullParameter(soundEvent, "soundEvent");
      super();
      this.cycleId = cycleId;
      this.dimension = dimension;
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.weaponIdentity = weaponIdentity;
      this.reloadRevision = reloadRevision;
      this.soundEvent = soundEvent;
      this.remainingTicks = remainingTicks;
      this.localOnly = localOnly;
      this.stop = stop;
   }

   @NotNull
   public final UUID getCycleId() {
      return this.cycleId;
   }

   @NotNull
   public final ResourceLocation getDimension() {
      return this.dimension;
   }

   public final int getVehicleId() {
      return this.vehicleId;
   }

   @NotNull
   public final UUID getVehicleUuid() {
      return this.vehicleUuid;
   }

   @NotNull
   public final String getWeaponIdentity() {
      return this.weaponIdentity;
   }

   public final int getReloadRevision() {
      return this.reloadRevision;
   }

   @NotNull
   public final ResourceLocation getSoundEvent() {
      return this.soundEvent;
   }

   public final int getRemainingTicks() {
      return this.remainingTicks;
   }

   public final boolean getLocalOnly() {
      return this.localOnly;
   }

   public final boolean getStop() {
      return this.stop;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (!StringsKt.isBlank(this.weaponIdentity) && this.weaponIdentity.length() <= 128 && this.reloadRevision > 0) {
         int var2 = this.remainingTicks;
         if (0 <= var2 ? var2 < 1201 : false) {
            VehicleReloadSounds.INSTANCE.handle(this);
            return;
         }
      }
   }

   @NotNull
   public final UUID component1() {
      return this.cycleId;
   }

   @NotNull
   public final ResourceLocation component2() {
      return this.dimension;
   }

   public final int component3() {
      return this.vehicleId;
   }

   @NotNull
   public final UUID component4() {
      return this.vehicleUuid;
   }

   @NotNull
   public final String component5() {
      return this.weaponIdentity;
   }

   public final int component6() {
      return this.reloadRevision;
   }

   @NotNull
   public final ResourceLocation component7() {
      return this.soundEvent;
   }

   public final int component8() {
      return this.remainingTicks;
   }

   public final boolean component9() {
      return this.localOnly;
   }

   public final boolean component10() {
      return this.stop;
   }

   @NotNull
   public final VehicleReloadSoundMessage copy(
      @NotNull UUID cycleId,
      @NotNull ResourceLocation dimension,
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull String weaponIdentity,
      int reloadRevision,
      @NotNull ResourceLocation soundEvent,
      int remainingTicks,
      boolean localOnly,
      boolean stop
   ) {
      Intrinsics.checkNotNullParameter(cycleId, "cycleId");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(weaponIdentity, "weaponIdentity");
      Intrinsics.checkNotNullParameter(soundEvent, "soundEvent");
      return new VehicleReloadSoundMessage(
         cycleId, dimension, vehicleId, vehicleUuid, weaponIdentity, reloadRevision, soundEvent, remainingTicks, localOnly, stop
      );
   }

   // $VF: synthetic method
   public static VehicleReloadSoundMessage copy$default(
      VehicleReloadSoundMessage var0,
      UUID var1,
      ResourceLocation var2,
      int var3,
      UUID var4,
      String var5,
      int var6,
      ResourceLocation var7,
      int var8,
      boolean var9,
      boolean var10,
      int var11,
      Object var12
   ) {
      if ((var11 & 1) != 0) {
         var1 = var0.cycleId;
      }

      if ((var11 & 2) != 0) {
         var2 = var0.dimension;
      }

      if ((var11 & 4) != 0) {
         var3 = var0.vehicleId;
      }

      if ((var11 & 8) != 0) {
         var4 = var0.vehicleUuid;
      }

      if ((var11 & 16) != 0) {
         var5 = var0.weaponIdentity;
      }

      if ((var11 & 32) != 0) {
         var6 = var0.reloadRevision;
      }

      if ((var11 & 64) != 0) {
         var7 = var0.soundEvent;
      }

      if ((var11 & 128) != 0) {
         var8 = var0.remainingTicks;
      }

      if ((var11 & 256) != 0) {
         var9 = var0.localOnly;
      }

      if ((var11 & 512) != 0) {
         var10 = var0.stop;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleReloadSoundMessage(cycleId="
         + this.cycleId
         + ", dimension="
         + this.dimension
         + ", vehicleId="
         + this.vehicleId
         + ", vehicleUuid="
         + this.vehicleUuid
         + ", weaponIdentity="
         + this.weaponIdentity
         + ", reloadRevision="
         + this.reloadRevision
         + ", soundEvent="
         + this.soundEvent
         + ", remainingTicks="
         + this.remainingTicks
         + ", localOnly="
         + this.localOnly
         + ", stop="
         + this.stop
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.cycleId.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Integer.hashCode(this.vehicleId);
      result = result * 31 + this.vehicleUuid.hashCode();
      result = result * 31 + this.weaponIdentity.hashCode();
      result = result * 31 + Integer.hashCode(this.reloadRevision);
      result = result * 31 + this.soundEvent.hashCode();
      result = result * 31 + Integer.hashCode(this.remainingTicks);
      result = result * 31 + Boolean.hashCode(this.localOnly);
      return result * 31 + Boolean.hashCode(this.stop);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleReloadSoundMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.cycleId, var2.cycleId)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
         return false;
      } else if (!Intrinsics.areEqual(this.weaponIdentity, var2.weaponIdentity)) {
         return false;
      } else if (this.reloadRevision != var2.reloadRevision) {
         return false;
      } else if (!Intrinsics.areEqual(this.soundEvent, var2.soundEvent)) {
         return false;
      } else if (this.remainingTicks != var2.remainingTicks) {
         return false;
      } else {
         return this.localOnly != var2.localOnly ? false : this.stop == var2.stop;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(VehicleReloadSoundMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)UUIDSerializer.INSTANCE, self.cycleId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dimension);
      output.encodeIntElement(serialDesc, 2, self.vehicleId);
      output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)UUIDSerializer.INSTANCE, self.vehicleUuid);
      output.encodeStringElement(serialDesc, 4, self.weaponIdentity);
      output.encodeIntElement(serialDesc, 5, self.reloadRevision);
      output.encodeSerializableElement(serialDesc, 6, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.soundEvent);
      output.encodeIntElement(serialDesc, 7, self.remainingTicks);
      output.encodeBooleanElement(serialDesc, 8, self.localOnly);
      output.encodeBooleanElement(serialDesc, 9, self.stop);
   }

   // $VF: synthetic method
   public VehicleReloadSoundMessage(
      int seen0,
      UUID cycleId,
      ResourceLocation dimension,
      int vehicleId,
      UUID vehicleUuid,
      String weaponIdentity,
      int reloadRevision,
      ResourceLocation soundEvent,
      int remainingTicks,
      boolean localOnly,
      boolean stop,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (1023 != (1023 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1023, VehicleReloadSoundMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.cycleId = cycleId;
      this.dimension = dimension;
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.weaponIdentity = weaponIdentity;
      this.reloadRevision = reloadRevision;
      this.soundEvent = soundEvent;
      this.remainingTicks = remainingTicks;
      this.localOnly = localOnly;
      this.stop = stop;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<VehicleReloadSoundMessage> {
      @NotNull
      public static final VehicleReloadSoundMessage.$serializer INSTANCE = new VehicleReloadSoundMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull VehicleReloadSoundMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         VehicleReloadSoundMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final VehicleReloadSoundMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         UUID var6 = null;
         ResourceLocation var7 = null;
         int var8 = 0;
         UUID var9 = null;
         String var10 = null;
         int var11 = 0;
         ResourceLocation var12 = null;
         int var13 = 0;
         boolean var14 = false;
         boolean var15 = false;
         CompositeDecoder var16 = decoder.beginStructure(var2);
         if (var16.decodeSequentially()) {
            var6 = (UUID)var16.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (ResourceLocation)var16.decodeSerializableElement(var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = var16.decodeIntElement(var2, 2);
            var5 |= 4;
            var9 = (UUID)var16.decodeSerializableElement(var2, 3, (DeserializationStrategy)UUIDSerializer.INSTANCE, var9);
            var5 |= 8;
            var10 = var16.decodeStringElement(var2, 4);
            var5 |= 16;
            var11 = var16.decodeIntElement(var2, 5);
            var5 |= 32;
            var12 = (ResourceLocation)var16.decodeSerializableElement(var2, 6, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var12);
            var5 |= 64;
            var13 = var16.decodeIntElement(var2, 7);
            var5 |= 128;
            var14 = var16.decodeBooleanElement(var2, 8);
            var5 |= 256;
            var15 = var16.decodeBooleanElement(var2, 9);
            var5 |= 512;
         } else {
            while (var3) {
               int var4 = var16.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (UUID)var16.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (ResourceLocation)var16.decodeSerializableElement(var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var16.decodeIntElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (UUID)var16.decodeSerializableElement(var2, 3, (DeserializationStrategy)UUIDSerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var16.decodeStringElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var16.decodeIntElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = (ResourceLocation)var16.decodeSerializableElement(var2, 6, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var12);
                     var5 |= 64;
                     break;
                  case 7:
                     var13 = var16.decodeIntElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var14 = var16.decodeBooleanElement(var2, 8);
                     var5 |= 256;
                     break;
                  case 9:
                     var15 = var16.decodeBooleanElement(var2, 9);
                     var5 |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var16.endStructure(var2);
         return new VehicleReloadSoundMessage(var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            UUIDSerializer.INSTANCE,
            ResourceLocationSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            UUIDSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            ResourceLocationSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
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
         this.serialize(encoder, (VehicleReloadSoundMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.VehicleReloadSoundMessage", INSTANCE, 10
         );
         var0.addElement("cycleId", false);
         var0.addElement("dimension", false);
         var0.addElement("vehicleId", false);
         var0.addElement("vehicleUuid", false);
         var0.addElement("weaponIdentity", false);
         var0.addElement("reloadRevision", false);
         var0.addElement("soundEvent", false);
         var0.addElement("remainingTicks", false);
         var0.addElement("localOnly", false);
         var0.addElement("stop", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleReloadSoundMessage> serializer() {
         return (KSerializer<VehicleReloadSoundMessage>)VehicleReloadSoundMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
