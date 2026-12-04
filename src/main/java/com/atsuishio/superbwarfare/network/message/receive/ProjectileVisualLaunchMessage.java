package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.ClientProjectileVisuals;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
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
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectileVisualLaunchMessage extends ClientPacketPayload {
   @NotNull
   public static final ProjectileVisualLaunchMessage.Companion Companion = new ProjectileVisualLaunchMessage.Companion(null);
   @NotNull
   private final UUID id;
   @NotNull
   private final Vec3 position;
   @NotNull
   private final Vec3 velocity;
   private final float gravity;
   private final int flight;
   private final int profileHandle;
   private final long shotSequence;
   private final boolean fast;
   private final boolean clipsTerrain;
   private final float red;
   private final float green;
   private final float blue;

   public ProjectileVisualLaunchMessage(
      @NotNull UUID id,
      @NotNull Vec3 position,
      @NotNull Vec3 velocity,
      float gravity,
      int flight,
      int profileHandle,
      long shotSequence,
      boolean fast,
      boolean clipsTerrain,
      float red,
      float green,
      float blue
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      super();
      this.id = id;
      this.position = position;
      this.velocity = velocity;
      this.gravity = gravity;
      this.flight = flight;
      this.profileHandle = profileHandle;
      this.shotSequence = shotSequence;
      this.fast = fast;
      this.clipsTerrain = clipsTerrain;
      this.red = red;
      this.green = green;
      this.blue = blue;
      int var14 = this.flight;
      if ((2 <= var14 ? var14 >= 24002 : true) || this.profileHandle < 0) {
         String var15 = "Failed requirement.";
         throw new IllegalArgumentException(var15.toString());
      }
   }

   @NotNull
   public final UUID getId() {
      return this.id;
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   @NotNull
   public final Vec3 getVelocity() {
      return this.velocity;
   }

   public final float getGravity() {
      return this.gravity;
   }

   public final int getFlight() {
      return this.flight;
   }

   public final int getProfileHandle() {
      return this.profileHandle;
   }

   public final long getShotSequence() {
      return this.shotSequence;
   }

   public final boolean getFast() {
      return this.fast;
   }

   public final boolean getClipsTerrain() {
      return this.clipsTerrain;
   }

   public final float getRed() {
      return this.red;
   }

   public final float getGreen() {
      return this.green;
   }

   public final float getBlue() {
      return this.blue;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientProjectileVisuals.INSTANCE.launch$superbwarfare(this);
   }

   @NotNull
   public final UUID component1() {
      return this.id;
   }

   @NotNull
   public final Vec3 component2() {
      return this.position;
   }

   @NotNull
   public final Vec3 component3() {
      return this.velocity;
   }

   public final float component4() {
      return this.gravity;
   }

   public final int component5() {
      return this.flight;
   }

   public final int component6() {
      return this.profileHandle;
   }

   public final long component7() {
      return this.shotSequence;
   }

   public final boolean component8() {
      return this.fast;
   }

   public final boolean component9() {
      return this.clipsTerrain;
   }

   public final float component10() {
      return this.red;
   }

   public final float component11() {
      return this.green;
   }

   public final float component12() {
      return this.blue;
   }

   @NotNull
   public final ProjectileVisualLaunchMessage copy(
      @NotNull UUID id,
      @NotNull Vec3 position,
      @NotNull Vec3 velocity,
      float gravity,
      int flight,
      int profileHandle,
      long shotSequence,
      boolean fast,
      boolean clipsTerrain,
      float red,
      float green,
      float blue
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      return new ProjectileVisualLaunchMessage(id, position, velocity, gravity, flight, profileHandle, shotSequence, fast, clipsTerrain, red, green, blue);
   }

   // $VF: synthetic method
   public static ProjectileVisualLaunchMessage copy$default(
      ProjectileVisualLaunchMessage var0,
      UUID var1,
      Vec3 var2,
      Vec3 var3,
      float var4,
      int var5,
      int var6,
      long var7,
      boolean var9,
      boolean var10,
      float var11,
      float var12,
      float var13,
      int var14,
      Object var15
   ) {
      if ((var14 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var14 & 2) != 0) {
         var2 = var0.position;
      }

      if ((var14 & 4) != 0) {
         var3 = var0.velocity;
      }

      if ((var14 & 8) != 0) {
         var4 = var0.gravity;
      }

      if ((var14 & 16) != 0) {
         var5 = var0.flight;
      }

      if ((var14 & 32) != 0) {
         var6 = var0.profileHandle;
      }

      if ((var14 & 64) != 0) {
         var7 = var0.shotSequence;
      }

      if ((var14 & 128) != 0) {
         var9 = var0.fast;
      }

      if ((var14 & 256) != 0) {
         var10 = var0.clipsTerrain;
      }

      if ((var14 & 512) != 0) {
         var11 = var0.red;
      }

      if ((var14 & 1024) != 0) {
         var12 = var0.green;
      }

      if ((var14 & 2048) != 0) {
         var13 = var0.blue;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var9, var10, var11, var12, var13);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileVisualLaunchMessage(id="
         + this.id
         + ", position="
         + this.position
         + ", velocity="
         + this.velocity
         + ", gravity="
         + this.gravity
         + ", flight="
         + this.flight
         + ", profileHandle="
         + this.profileHandle
         + ", shotSequence="
         + this.shotSequence
         + ", fast="
         + this.fast
         + ", clipsTerrain="
         + this.clipsTerrain
         + ", red="
         + this.red
         + ", green="
         + this.green
         + ", blue="
         + this.blue
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.id.hashCode();
      result = result * 31 + this.position.hashCode();
      result = result * 31 + this.velocity.hashCode();
      result = result * 31 + Float.hashCode(this.gravity);
      result = result * 31 + Integer.hashCode(this.flight);
      result = result * 31 + Integer.hashCode(this.profileHandle);
      result = result * 31 + Long.hashCode(this.shotSequence);
      result = result * 31 + Boolean.hashCode(this.fast);
      result = result * 31 + Boolean.hashCode(this.clipsTerrain);
      result = result * 31 + Float.hashCode(this.red);
      result = result * 31 + Float.hashCode(this.green);
      return result * 31 + Float.hashCode(this.blue);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileVisualLaunchMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.id, var2.id)) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else if (!Intrinsics.areEqual(this.velocity, var2.velocity)) {
         return false;
      } else if (Float.compare(this.gravity, var2.gravity) != 0) {
         return false;
      } else if (this.flight != var2.flight) {
         return false;
      } else if (this.profileHandle != var2.profileHandle) {
         return false;
      } else if (this.shotSequence != var2.shotSequence) {
         return false;
      } else if (this.fast != var2.fast) {
         return false;
      } else if (this.clipsTerrain != var2.clipsTerrain) {
         return false;
      } else if (Float.compare(this.red, var2.red) != 0) {
         return false;
      } else {
         return Float.compare(this.green, var2.green) != 0 ? false : Float.compare(this.blue, var2.blue) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileVisualLaunchMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)UUIDSerializer.INSTANCE, self.id);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)Vec3Serializer.INSTANCE, self.position);
      output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)Vec3Serializer.INSTANCE, self.velocity);
      output.encodeFloatElement(serialDesc, 3, self.gravity);
      output.encodeIntElement(serialDesc, 4, self.flight);
      output.encodeIntElement(serialDesc, 5, self.profileHandle);
      output.encodeLongElement(serialDesc, 6, self.shotSequence);
      output.encodeBooleanElement(serialDesc, 7, self.fast);
      output.encodeBooleanElement(serialDesc, 8, self.clipsTerrain);
      output.encodeFloatElement(serialDesc, 9, self.red);
      output.encodeFloatElement(serialDesc, 10, self.green);
      output.encodeFloatElement(serialDesc, 11, self.blue);
   }

   // $VF: synthetic method
   public ProjectileVisualLaunchMessage(
      int seen0,
      UUID id,
      Vec3 position,
      Vec3 velocity,
      float gravity,
      int flight,
      int profileHandle,
      long shotSequence,
      boolean fast,
      boolean clipsTerrain,
      float red,
      float green,
      float blue,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (4095 != (4095 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 4095, ProjectileVisualLaunchMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id;
      this.position = position;
      this.velocity = velocity;
      this.gravity = gravity;
      this.flight = flight;
      this.profileHandle = profileHandle;
      this.shotSequence = shotSequence;
      this.fast = fast;
      this.clipsTerrain = clipsTerrain;
      this.red = red;
      this.green = green;
      this.blue = blue;
      int var16 = this.flight;
      if ((2 <= var16 ? var16 >= 24002 : true) || this.profileHandle < 0) {
         String var17 = "Failed requirement.";
         throw new IllegalArgumentException(var17.toString());
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileVisualLaunchMessage> {
      @NotNull
      public static final ProjectileVisualLaunchMessage.$serializer INSTANCE = new ProjectileVisualLaunchMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileVisualLaunchMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileVisualLaunchMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileVisualLaunchMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         UUID var6 = null;
         Vec3 var7 = null;
         Vec3 var8 = null;
         float var9 = 0.0F;
         int var10 = 0;
         int var11 = 0;
         long var12 = 0L;
         boolean var14 = false;
         boolean var15 = false;
         float var16 = 0.0F;
         float var17 = 0.0F;
         float var18 = 0.0F;
         CompositeDecoder var19 = decoder.beginStructure(var2);
         if (var19.decodeSequentially()) {
            var6 = (UUID)var19.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (Vec3)var19.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (Vec3)var19.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
            var5 |= 4;
            var9 = var19.decodeFloatElement(var2, 3);
            var5 |= 8;
            var10 = var19.decodeIntElement(var2, 4);
            var5 |= 16;
            var11 = var19.decodeIntElement(var2, 5);
            var5 |= 32;
            var12 = var19.decodeLongElement(var2, 6);
            var5 |= 64;
            var14 = var19.decodeBooleanElement(var2, 7);
            var5 |= 128;
            var15 = var19.decodeBooleanElement(var2, 8);
            var5 |= 256;
            var16 = var19.decodeFloatElement(var2, 9);
            var5 |= 512;
            var17 = var19.decodeFloatElement(var2, 10);
            var5 |= 1024;
            var18 = var19.decodeFloatElement(var2, 11);
            var5 |= 2048;
         } else {
            while (var3) {
               int var4 = var19.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (UUID)var19.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Vec3)var19.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (Vec3)var19.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var19.decodeFloatElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var19.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var19.decodeIntElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = var19.decodeLongElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var14 = var19.decodeBooleanElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var15 = var19.decodeBooleanElement(var2, 8);
                     var5 |= 256;
                     break;
                  case 9:
                     var16 = var19.decodeFloatElement(var2, 9);
                     var5 |= 512;
                     break;
                  case 10:
                     var17 = var19.decodeFloatElement(var2, 10);
                     var5 |= 1024;
                     break;
                  case 11:
                     var18 = var19.decodeFloatElement(var2, 11);
                     var5 |= 2048;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var19.endStructure(var2);
         return new ProjectileVisualLaunchMessage(var5, var6, var7, var8, var9, var10, var11, var12, var14, var15, var16, var17, var18, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            UUIDSerializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            FloatSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileVisualLaunchMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ProjectileVisualLaunchMessage", INSTANCE, 12
         );
         var0.addElement("id", false);
         var0.addElement("position", false);
         var0.addElement("velocity", false);
         var0.addElement("gravity", false);
         var0.addElement("flight", false);
         var0.addElement("profileHandle", false);
         var0.addElement("shotSequence", false);
         var0.addElement("fast", false);
         var0.addElement("clipsTerrain", false);
         var0.addElement("red", false);
         var0.addElement("green", false);
         var0.addElement("blue", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectileVisualLaunchMessage> serializer() {
         return (KSerializer<ProjectileVisualLaunchMessage>)ProjectileVisualLaunchMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
