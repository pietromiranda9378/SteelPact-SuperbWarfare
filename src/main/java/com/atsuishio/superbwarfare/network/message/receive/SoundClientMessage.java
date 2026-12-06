package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.sound.AttributedVehicleSound;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class SoundClientMessage extends ClientPacketPayload {
   @NotNull
   public static final SoundClientMessage.Companion Companion = new SoundClientMessage.Companion(null);
   @NotNull
   private final ResourceLocation location;
   private final double x;
   private final double y;
   private final double z;
   private final float radius;
   private final float pitch;
   @NotNull
   private final UUID sender;
   @Nullable
   private final UUID sourceEntity;
   @Nullable
   private final String sourceWeapon;
   @Nullable
   private final String channel;

   public SoundClientMessage(
      @NotNull ResourceLocation location,
      double x,
      double y,
      double z,
      float radius,
      float pitch,
      @NotNull UUID sender,
      @Nullable UUID sourceEntity,
      @Nullable String sourceWeapon,
      @Nullable String channel
   ) {
      super();
      Intrinsics.checkNotNullParameter(location, "location");
      Intrinsics.checkNotNullParameter(sender, "sender");
      this.location = location;
      this.x = x;
      this.y = y;
      this.z = z;
      this.radius = radius;
      this.pitch = pitch;
      this.sender = sender;
      this.sourceEntity = sourceEntity;
      this.sourceWeapon = sourceWeapon;
      this.channel = channel;
   }

   // $VF: synthetic method
   public SoundClientMessage(
      ResourceLocation var1,
      double var2,
      double var4,
      double var6,
      float var8,
      float var9,
      UUID var10,
      UUID var11,
      String var12,
      String var13,
      int var14,
      DefaultConstructorMarker var15
   ) {
      this(var1, var2, var4, var6, var8, var9, var10, ((var14 & 128) != 0 ? (null) : var11), ((var14 & 256) != 0 ? (null) : var12), ((var14 & 512) != 0 ? (null) : var13));
   }

   @NotNull
   public final ResourceLocation getLocation() {
      return this.location;
   }

   public final double getX() {
      return this.x;
   }

   public final double getY() {
      return this.y;
   }

   public final double getZ() {
      return this.z;
   }

   public final float getRadius() {
      return this.radius;
   }

   public final float getPitch() {
      return this.pitch;
   }

   @NotNull
   public final UUID getSender() {
      return this.sender;
   }

   @Nullable
   public final UUID getSourceEntity() {
      return this.sourceEntity;
   }

   @Nullable
   public final String getSourceWeapon() {
      return this.sourceWeapon;
   }

   @Nullable
   public final String getChannel() {
      return this.channel;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "this");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         if ((this.sourceWeapon == null || this.sourceWeapon.length() <= 128) && (this.channel == null || this.channel.length() <= 96)) {
            if (!Intrinsics.areEqual(player.getUUID(), this.sender)
               || MinecraftUtil.getOptions().getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
               SoundEvent sound = SoundEvent.createVariableRangeEvent(this.location);
               double distance = player.position().distanceTo(new Vec3(this.x, this.y, this.z));
               int delay$iv = (int)(distance / 17);
               int $i$f$queueClientWorkIfDelayed = 0;
               if (delay$iv > 0) {
                  final LocalPlayer _player = player;
                  final SoundEvent _sound = sound;
                  Mod.Companion.queueClientWork(delay$iv, () -> {
                     if (Minecraft.getInstance().level == _player.level()) {
                        if (this.getSourceEntity() == null) {
                           _player.level()
                              .playSound((Player)_player, this.getX(), this.getY(), this.getZ(), _sound, SoundSource.BLOCKS, this.getRadius(), this.getPitch());
                        } else {
                           SoundManager var21 = Minecraft.getInstance().getSoundManager();
                           ResourceLocation var9 = _sound.getLocation();
                           SoundSource var10 = SoundSource.BLOCKS;
                           float var11 = this.getRadius();
                           float var12 = this.getPitch();
                           RandomSource var13 = RandomSource.create();
                           Attenuation var14 = Attenuation.LINEAR;
                           double var15 = this.getX();
                           double var17 = this.getY();
                           double var19 = this.getZ();
                           var21.play((SoundInstance)(new AttributedSimpleSound(var9, var10, var11, var12, var13, false, 0, var14, var15, var17, var19) {
                              @Override
                              public UUID eliteSourceEntity() {
                                 return SoundClientMessage.this.getSourceEntity();
                              }

                              @Override
                              public String eliteWeapon() {
                                 return SoundClientMessage.this.getSourceWeapon();
                              }

                              @Override
                              public String eliteChannel() {
                                 String var10000x = SoundClientMessage.this.getChannel();
                                 if (var10000x == null) {
                                    var10000x = "vehicle_sound";
                                 }

                                 return var10000x;
                              }
                           }));
                        }
                     }
                  });
               } else {
                  int $i$a$_queueClientWorkIfDelayed_SoundClientMessage$handler$1 = 0;
                  if (Minecraft.getInstance().level == player.level()) {
                     if (this.getSourceEntity() == null) {
                        player.level()
                           .playSound((Player)player, this.getX(), this.getY(), this.getZ(), sound, SoundSource.BLOCKS, this.getRadius(), this.getPitch());
                     } else {
                        SoundManager var21 = Minecraft.getInstance().getSoundManager();
                        ResourceLocation var9 = sound.getLocation();
                        SoundSource var10 = SoundSource.BLOCKS;
                        float var11 = this.getRadius();
                        float var12 = this.getPitch();
                        RandomSource var13 = RandomSource.create();
                        Attenuation var14 = Attenuation.LINEAR;
                        double var15 = this.getX();
                        double var17 = this.getY();
                        double var19 = this.getZ();
                        var21.play((SoundInstance)(new AttributedSimpleSound(var9, var10, var11, var12, var13, false, 0, var14, var15, var17, var19) {
                           @Override
                           public UUID eliteSourceEntity() {
                              return SoundClientMessage.this.getSourceEntity();
                           }

                           @Override
                           public String eliteWeapon() {
                              return SoundClientMessage.this.getSourceWeapon();
                           }

                           @Override
                           public String eliteChannel() {
                              String var10000x = SoundClientMessage.this.getChannel();
                              if (var10000x == null) {
                                 var10000x = "vehicle_sound";
                              }

                              return var10000x;
                           }
                        }));
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   public final ResourceLocation component1() {
      return this.location;
   }

   public final double component2() {
      return this.x;
   }

   public final double component3() {
      return this.y;
   }

   public final double component4() {
      return this.z;
   }

   public final float component5() {
      return this.radius;
   }

   public final float component6() {
      return this.pitch;
   }

   @NotNull
   public final UUID component7() {
      return this.sender;
   }

   @Nullable
   public final UUID component8() {
      return this.sourceEntity;
   }

   @Nullable
   public final String component9() {
      return this.sourceWeapon;
   }

   @Nullable
   public final String component10() {
      return this.channel;
   }

   @NotNull
   public final SoundClientMessage copy(
      @NotNull ResourceLocation location,
      double x,
      double y,
      double z,
      float radius,
      float pitch,
      @NotNull UUID sender,
      @Nullable UUID sourceEntity,
      @Nullable String sourceWeapon,
      @Nullable String channel
   ) {
      Intrinsics.checkNotNullParameter(location, "location");
      Intrinsics.checkNotNullParameter(sender, "sender");
      return new SoundClientMessage(location, x, y, z, radius, pitch, sender, sourceEntity, sourceWeapon, channel);
   }

   // $VF: synthetic method
   public static SoundClientMessage copy$default(
      SoundClientMessage var0,
      ResourceLocation var1,
      double var2,
      double var4,
      double var6,
      float var8,
      float var9,
      UUID var10,
      UUID var11,
      String var12,
      String var13,
      int var14,
      Object var15
   ) {
      if ((var14 & 1) != 0) {
         var1 = var0.location;
      }

      if ((var14 & 2) != 0) {
         var2 = var0.x;
      }

      if ((var14 & 4) != 0) {
         var4 = var0.y;
      }

      if ((var14 & 8) != 0) {
         var6 = var0.z;
      }

      if ((var14 & 16) != 0) {
         var8 = var0.radius;
      }

      if ((var14 & 32) != 0) {
         var9 = var0.pitch;
      }

      if ((var14 & 64) != 0) {
         var10 = var0.sender;
      }

      if ((var14 & 128) != 0) {
         var11 = var0.sourceEntity;
      }

      if ((var14 & 256) != 0) {
         var12 = var0.sourceWeapon;
      }

      if ((var14 & 512) != 0) {
         var13 = var0.channel;
      }

      return var0.copy(var1, var2, var4, var6, var8, var9, var10, var11, var12, var13);
   }

   @NotNull
   @Override
   public String toString() {
      return "SoundClientMessage(location="
         + this.location
         + ", x="
         + this.x
         + ", y="
         + this.y
         + ", z="
         + this.z
         + ", radius="
         + this.radius
         + ", pitch="
         + this.pitch
         + ", sender="
         + this.sender
         + ", sourceEntity="
         + this.sourceEntity
         + ", sourceWeapon="
         + this.sourceWeapon
         + ", channel="
         + this.channel
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.location.hashCode();
      result = result * 31 + Double.hashCode(this.x);
      result = result * 31 + Double.hashCode(this.y);
      result = result * 31 + Double.hashCode(this.z);
      result = result * 31 + Float.hashCode(this.radius);
      result = result * 31 + Float.hashCode(this.pitch);
      result = result * 31 + this.sender.hashCode();
      result = result * 31 + (this.sourceEntity == null ? 0 : this.sourceEntity.hashCode());
      result = result * 31 + (this.sourceWeapon == null ? 0 : this.sourceWeapon.hashCode());
      return result * 31 + (this.channel == null ? 0 : this.channel.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SoundClientMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.location, var2.location)) {
         return false;
      } else if (Double.compare(this.x, var2.x) != 0) {
         return false;
      } else if (Double.compare(this.y, var2.y) != 0) {
         return false;
      } else if (Double.compare(this.z, var2.z) != 0) {
         return false;
      } else if (Float.compare(this.radius, var2.radius) != 0) {
         return false;
      } else if (Float.compare(this.pitch, var2.pitch) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.sender, var2.sender)) {
         return false;
      } else if (!Intrinsics.areEqual(this.sourceEntity, var2.sourceEntity)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.sourceWeapon, var2.sourceWeapon) ? false : Intrinsics.areEqual(this.channel, var2.channel);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SoundClientMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.location);
      output.encodeDoubleElement(serialDesc, 1, self.x);
      output.encodeDoubleElement(serialDesc, 2, self.y);
      output.encodeDoubleElement(serialDesc, 3, self.z);
      output.encodeFloatElement(serialDesc, 4, self.radius);
      output.encodeFloatElement(serialDesc, 5, self.pitch);
      output.encodeSerializableElement(serialDesc, 6, (SerializationStrategy)UUIDSerializer.INSTANCE, self.sender);
      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : self.sourceEntity != null) {
         output.encodeNullableSerializableElement(serialDesc, 7, (SerializationStrategy)UUIDSerializer.INSTANCE, self.sourceEntity);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : self.sourceWeapon != null) {
         output.encodeNullableSerializableElement(serialDesc, 8, (SerializationStrategy)StringSerializer.INSTANCE, self.sourceWeapon);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : self.channel != null) {
         output.encodeNullableSerializableElement(serialDesc, 9, (SerializationStrategy)StringSerializer.INSTANCE, self.channel);
      }
   }

   // $VF: synthetic method
   public SoundClientMessage(
      int seen0,
      ResourceLocation location,
      double x,
      double y,
      double z,
      float radius,
      float pitch,
      UUID sender,
      UUID sourceEntity,
      String sourceWeapon,
      String channel,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      super();
      if (127 != (127 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 127, SoundClientMessage.$serializer.INSTANCE.getDescriptor());
      }
      this.location = location;
      this.x = x;
      this.y = y;
      this.z = z;
      this.radius = radius;
      this.pitch = pitch;
      this.sender = sender;
      if ((seen0 & 128) == 0) {
         this.sourceEntity = null;
      } else {
         this.sourceEntity = sourceEntity;
      }

      if ((seen0 & 256) == 0) {
         this.sourceWeapon = null;
      } else {
         this.sourceWeapon = sourceWeapon;
      }

      if ((seen0 & 512) == 0) {
         this.channel = null;
      } else {
         this.channel = channel;
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public static class $serializer implements GeneratedSerializer<SoundClientMessage> {
      @NotNull
      public static final SoundClientMessage.$serializer INSTANCE = new SoundClientMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SoundClientMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SoundClientMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SoundClientMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         ResourceLocation var6 = null;
         double var7 = 0.0;
         double var9 = 0.0;
         double var11 = 0.0;
         float var13 = 0.0F;
         float var14 = 0.0F;
         UUID var15 = null;
         UUID var16 = null;
         String var17 = null;
         String var18 = null;
         CompositeDecoder var19 = decoder.beginStructure(var2);
         if (var19.decodeSequentially()) {
            var6 = (ResourceLocation)var19.decodeSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = var19.decodeDoubleElement(var2, 1);
            var5 |= 2;
            var9 = var19.decodeDoubleElement(var2, 2);
            var5 |= 4;
            var11 = var19.decodeDoubleElement(var2, 3);
            var5 |= 8;
            var13 = var19.decodeFloatElement(var2, 4);
            var5 |= 16;
            var14 = var19.decodeFloatElement(var2, 5);
            var5 |= 32;
            var15 = (UUID)var19.decodeSerializableElement(var2, 6, (DeserializationStrategy)UUIDSerializer.INSTANCE, var15);
            var5 |= 64;
            var16 = (UUID)var19.decodeNullableSerializableElement(var2, 7, (DeserializationStrategy)UUIDSerializer.INSTANCE, var16);
            var5 |= 128;
            var17 = (String)var19.decodeNullableSerializableElement(var2, 8, (DeserializationStrategy)StringSerializer.INSTANCE, var17);
            var5 |= 256;
            var18 = (String)var19.decodeNullableSerializableElement(var2, 9, (DeserializationStrategy)StringSerializer.INSTANCE, var18);
            var5 |= 512;
         } else {
            while (var3) {
               int var4 = var19.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (ResourceLocation)var19.decodeSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var19.decodeDoubleElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var9 = var19.decodeDoubleElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var11 = var19.decodeDoubleElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var13 = var19.decodeFloatElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var14 = var19.decodeFloatElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var15 = (UUID)var19.decodeSerializableElement(var2, 6, (DeserializationStrategy)UUIDSerializer.INSTANCE, var15);
                     var5 |= 64;
                     break;
                  case 7:
                     var16 = (UUID)var19.decodeNullableSerializableElement(var2, 7, (DeserializationStrategy)UUIDSerializer.INSTANCE, var16);
                     var5 |= 128;
                     break;
                  case 8:
                     var17 = (String)var19.decodeNullableSerializableElement(var2, 8, (DeserializationStrategy)StringSerializer.INSTANCE, var17);
                     var5 |= 256;
                     break;
                  case 9:
                     var18 = (String)var19.decodeNullableSerializableElement(var2, 9, (DeserializationStrategy)StringSerializer.INSTANCE, var18);
                     var5 |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var19.endStructure(var2);
         return new SoundClientMessage(var5, var6, var7, var9, var11, var13, var14, var15, var16, var17, var18, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            ResourceLocationSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            UUIDSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(UUIDSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE)
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }



      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.SoundClientMessage", INSTANCE, 10
         );
         var0.addElement("location", false);
         var0.addElement("x", false);
         var0.addElement("y", false);
         var0.addElement("z", false);
         var0.addElement("radius", false);
         var0.addElement("pitch", false);
         var0.addElement("sender", false);
         var0.addElement("sourceEntity", true);
         var0.addElement("sourceWeapon", true);
         var0.addElement("channel", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SoundClientMessage> serializer() {
         return (KSerializer<SoundClientMessage>)SoundClientMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   private static abstract class AttributedSimpleSound extends net.minecraft.client.resources.sounds.SimpleSoundInstance implements AttributedVehicleSound {
      AttributedSimpleSound(ResourceLocation loc, SoundSource src, float vol, float pitch, RandomSource rng, boolean loop, int delay, Attenuation att, double x, double y, double z) {
         super(loc, src, vol, pitch, rng, loop, delay, att, x, y, z, false);
      }
   }
}