package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class SeekingWeaponWarningMessage extends ServerPacketPayload {
   @NotNull
   public static final SeekingWeaponWarningMessage.Companion Companion = new SeekingWeaponWarningMessage.Companion(null);
   private final boolean lockOn;
   @NotNull
   private final UUID uuid;

   public SeekingWeaponWarningMessage(boolean lockOn, @NotNull UUID uuid) {
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      super();
      this.lockOn = lockOn;
      this.uuid = uuid;
   }

   public final boolean getLockOn() {
      return this.lockOn;
   }

   @NotNull
   public final UUID getUuid() {
      return this.uuid;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      Level var10000 = player.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      Entity var4 = EntityFindUtil.findEntity(var10000, this.uuid.toString());
      if (var4 != null) {
         Entity entity = var4;
         entity.level()
            .playSound(
               null,
               entity.getOnPos(),
               entity instanceof Pig
                  ? SoundEvents.PIG_HURT
                  : (this.lockOn ? (SoundEvent)ModSounds.LOCKED_WARNING.get() : (SoundEvent)ModSounds.LOCKING_WARNING.get()),
               SoundSource.PLAYERS,
               2.0F,
               1.0F
            );
      }
   }

   public final boolean component1() {
      return this.lockOn;
   }

   @NotNull
   public final UUID component2() {
      return this.uuid;
   }

   @NotNull
   public final SeekingWeaponWarningMessage copy(boolean lockOn, @NotNull UUID uuid) {
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      return new SeekingWeaponWarningMessage(lockOn, uuid);
   }

   // $VF: synthetic method
   public static SeekingWeaponWarningMessage copy$default(SeekingWeaponWarningMessage var0, boolean var1, UUID var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.lockOn;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.uuid;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "SeekingWeaponWarningMessage(lockOn=" + this.lockOn + ", uuid=" + this.uuid + ")";
   }

   @Override
   public int hashCode() {
      int result = Boolean.hashCode(this.lockOn);
      return result * 31 + this.uuid.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SeekingWeaponWarningMessage var2)) {
         return false;
      } else {
         return this.lockOn != var2.lockOn ? false : Intrinsics.areEqual(this.uuid, var2.uuid);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SeekingWeaponWarningMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeBooleanElement(serialDesc, 0, self.lockOn);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.uuid);
   }

   // $VF: synthetic method
   public SeekingWeaponWarningMessage(int seen0, boolean lockOn, UUID uuid, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, SeekingWeaponWarningMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.lockOn = lockOn;
      this.uuid = uuid;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<SeekingWeaponWarningMessage> {
      @NotNull
      public static final SeekingWeaponWarningMessage.$serializer INSTANCE = new SeekingWeaponWarningMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SeekingWeaponWarningMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SeekingWeaponWarningMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SeekingWeaponWarningMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         boolean var6 = false;
         UUID var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeBooleanElement(var2, 0);
            var5 |= 1;
            var7 = (UUID)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeBooleanElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (UUID)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new SeekingWeaponWarningMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{BooleanSerializer.INSTANCE, UUIDSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (SeekingWeaponWarningMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.SeekingWeaponWarningMessage", INSTANCE, 2
         );
         var0.addElement("lockOn", false);
         var0.addElement("uuid", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SeekingWeaponWarningMessage> serializer() {
         return (KSerializer<SeekingWeaponWarningMessage>)SeekingWeaponWarningMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
