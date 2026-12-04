package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.effect.RicochetTracerPresentations;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.Collection;
import java.util.Iterator;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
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
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class RicochetTracerMessage extends ClientPacketPayload {
   @NotNull
   public static final RicochetTracerMessage.Companion Companion = new RicochetTracerMessage.Companion(null);
   @NotNull
   private final Vec3 position;
   @NotNull
   private final Vec3 velocity;
   private final float red;
   private final float green;
   private final float blue;
   private final float width;
   private final float gravity;
   public static final double MAX_SPEED = 64.0;
   public static final double AUDIENCE_RANGE = 256.0;

   public RicochetTracerMessage(@NotNull Vec3 position, @NotNull Vec3 velocity, float red, float green, float blue, float width, float gravity) {
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      super();
      this.position = position;
      this.velocity = velocity;
      this.red = red;
      this.green = green;
      this.blue = blue;
      this.width = width;
      this.gravity = gravity;
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   @NotNull
   public final Vec3 getVelocity() {
      return this.velocity;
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

   public final float getWidth() {
      return this.width;
   }

   public final float getGravity() {
      return this.gravity;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (this.valid()) {
         RicochetTracerPresentations.emit(this);
      }
   }

   public final boolean valid() {
      if (this.finite(this.position) && this.finite(this.velocity) && this.velocity.lengthSqr() <= 4096.0) {
         Float[] $this$all$iv = new Float[]{this.red, this.green, this.blue};
         var $this$all$ivx = CollectionsKt.listOf($this$all$iv);
         int $i$f$all = 0;
         boolean var10000;
         if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
            var10000 = true;
         } else {
            Iterator var3 = $this$all$ivx.iterator();

            while (true) {
               if (!var3.hasNext()) {
                  var10000 = true;
                  break;
               }

               Object element$iv = var3.next();
               float it = ((Number)element$iv).floatValue();
               int $i$a$-all-RicochetTracerMessage$valid$1 = 0;
               if (Float.isInfinite(it) || Float.isNaN(it) || (0.0F <= it ? !(it <= 1.0F) : true)) {
                  var10000 = false;
                  break;
               }
            }
         }

         if (var10000) {
            float var9 = this.width;
            if (!Float.isInfinite(var9) && !Float.isNaN(var9)) {
               float var10 = this.width;
               if (0.01F <= var10 ? var10 <= 4.0F : false) {
                  float var11 = this.gravity;
                  if (!Float.isInfinite(var11) && !Float.isNaN(var11)) {
                     float var12 = this.gravity;
                     if (0.0F <= var12 ? var12 <= 1.0F : false) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private final boolean finite(Vec3 v) {
      double var2 = v.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = v.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = v.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   @NotNull
   public final Vec3 component1() {
      return this.position;
   }

   @NotNull
   public final Vec3 component2() {
      return this.velocity;
   }

   public final float component3() {
      return this.red;
   }

   public final float component4() {
      return this.green;
   }

   public final float component5() {
      return this.blue;
   }

   public final float component6() {
      return this.width;
   }

   public final float component7() {
      return this.gravity;
   }

   @NotNull
   public final RicochetTracerMessage copy(@NotNull Vec3 position, @NotNull Vec3 velocity, float red, float green, float blue, float width, float gravity) {
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      return new RicochetTracerMessage(position, velocity, red, green, blue, width, gravity);
   }

   // $VF: synthetic method
   public static RicochetTracerMessage copy$default(
      RicochetTracerMessage var0, Vec3 var1, Vec3 var2, float var3, float var4, float var5, float var6, float var7, int var8, Object var9
   ) {
      if ((var8 & 1) != 0) {
         var1 = var0.position;
      }

      if ((var8 & 2) != 0) {
         var2 = var0.velocity;
      }

      if ((var8 & 4) != 0) {
         var3 = var0.red;
      }

      if ((var8 & 8) != 0) {
         var4 = var0.green;
      }

      if ((var8 & 16) != 0) {
         var5 = var0.blue;
      }

      if ((var8 & 32) != 0) {
         var6 = var0.width;
      }

      if ((var8 & 64) != 0) {
         var7 = var0.gravity;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7);
   }

   @NotNull
   @Override
   public String toString() {
      return "RicochetTracerMessage(position="
         + this.position
         + ", velocity="
         + this.velocity
         + ", red="
         + this.red
         + ", green="
         + this.green
         + ", blue="
         + this.blue
         + ", width="
         + this.width
         + ", gravity="
         + this.gravity
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.position.hashCode();
      result = result * 31 + this.velocity.hashCode();
      result = result * 31 + Float.hashCode(this.red);
      result = result * 31 + Float.hashCode(this.green);
      result = result * 31 + Float.hashCode(this.blue);
      result = result * 31 + Float.hashCode(this.width);
      return result * 31 + Float.hashCode(this.gravity);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RicochetTracerMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else if (!Intrinsics.areEqual(this.velocity, var2.velocity)) {
         return false;
      } else if (Float.compare(this.red, var2.red) != 0) {
         return false;
      } else if (Float.compare(this.green, var2.green) != 0) {
         return false;
      } else if (Float.compare(this.blue, var2.blue) != 0) {
         return false;
      } else {
         return Float.compare(this.width, var2.width) != 0 ? false : Float.compare(this.gravity, var2.gravity) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(RicochetTracerMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)Vec3Serializer.INSTANCE, self.position);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)Vec3Serializer.INSTANCE, self.velocity);
      output.encodeFloatElement(serialDesc, 2, self.red);
      output.encodeFloatElement(serialDesc, 3, self.green);
      output.encodeFloatElement(serialDesc, 4, self.blue);
      output.encodeFloatElement(serialDesc, 5, self.width);
      output.encodeFloatElement(serialDesc, 6, self.gravity);
   }

   // $VF: synthetic method
   public RicochetTracerMessage(
      int seen0,
      Vec3 position,
      Vec3 velocity,
      float red,
      float green,
      float blue,
      float width,
      float gravity,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (127 != (127 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 127, RicochetTracerMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.position = position;
      this.velocity = velocity;
      this.red = red;
      this.green = green;
      this.blue = blue;
      this.width = width;
      this.gravity = gravity;
   }

   @JvmStatic
   public static final void send(@NotNull ServerLevel level, @NotNull Vec3 position, @NotNull Vec3 velocity, @NotNull float[] rgb, float width, float gravity) {
      Companion.send(level, position, velocity, rgb, width, gravity);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<RicochetTracerMessage> {
      @NotNull
      public static final RicochetTracerMessage.$serializer INSTANCE = new RicochetTracerMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull RicochetTracerMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         RicochetTracerMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final RicochetTracerMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         Vec3 var6 = null;
         Vec3 var7 = null;
         float var8 = 0.0F;
         float var9 = 0.0F;
         float var10 = 0.0F;
         float var11 = 0.0F;
         float var12 = 0.0F;
         CompositeDecoder var13 = decoder.beginStructure(var2);
         if (var13.decodeSequentially()) {
            var6 = (Vec3)var13.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vec3Serializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (Vec3)var13.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
            var5 |= 2;
            var8 = var13.decodeFloatElement(var2, 2);
            var5 |= 4;
            var9 = var13.decodeFloatElement(var2, 3);
            var5 |= 8;
            var10 = var13.decodeFloatElement(var2, 4);
            var5 |= 16;
            var11 = var13.decodeFloatElement(var2, 5);
            var5 |= 32;
            var12 = var13.decodeFloatElement(var2, 6);
            var5 |= 64;
         } else {
            while (var3) {
               int var4 = var13.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (Vec3)var13.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vec3Serializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Vec3)var13.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var13.decodeFloatElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var13.decodeFloatElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var13.decodeFloatElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var13.decodeFloatElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = var13.decodeFloatElement(var2, 6);
                     var5 |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var13.endStructure(var2);
         return new RicochetTracerMessage(var5, var6, var7, var8, var9, var10, var11, var12, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            Vec3Serializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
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
         this.serialize(encoder, (RicochetTracerMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.RicochetTracerMessage", INSTANCE, 7
         );
         var0.addElement("position", false);
         var0.addElement("velocity", false);
         var0.addElement("red", false);
         var0.addElement("green", false);
         var0.addElement("blue", false);
         var0.addElement("width", false);
         var0.addElement("gravity", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void send(@NotNull ServerLevel level, @NotNull Vec3 position, @NotNull Vec3 velocity, @NotNull float[] rgb, float width, float gravity) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Intrinsics.checkNotNullParameter(rgb, "rgb");
         RicochetTracerMessage message = new RicochetTracerMessage(
            position,
            velocity,
            RangesKt.coerceIn(rgb[0], 0.0F, 1.0F),
            RangesKt.coerceIn(rgb[1], 0.0F, 1.0F),
            RangesKt.coerceIn(rgb[2], 0.0F, 1.0F),
            RangesKt.coerceIn(width, 0.01F, 4.0F),
            RangesKt.coerceIn(gravity, 0.0F, 1.0F)
         );
         if (message.valid()) {
            for (ServerPlayer player : level.players()) {
               if (player.distanceToSqr(position) <= 65536.0) {
                  Intrinsics.checkNotNull(player);
                  MinecraftUtil.sendPacketTo((Player)player, message);
               }
            }
         }
      }

      @NotNull
      public final KSerializer<RicochetTracerMessage> serializer() {
         return (KSerializer<RicochetTracerMessage>)RicochetTracerMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
