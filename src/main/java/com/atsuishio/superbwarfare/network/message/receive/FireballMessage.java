package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.effect.FireballPresentations;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.api.vehicle.render.VehicleDeathEffects;
import com.atsuishio.superbwarfare.client.debug.BlastRadiusDebug;
import com.atsuishio.superbwarfare.config.server.BlastConfig;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.blast.BlastModel;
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
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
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
public final class FireballMessage extends ClientPacketPayload {
   @NotNull
   public static final FireballMessage.Companion Companion = new FireballMessage.Companion(null);
   @NotNull
   private final Vec3 position;
   private final float radius;
   private final long seed;
   public static final float MIN_RADIUS = 0.01F;
   public static final float MAX_RADIUS = 64.0F;

   public FireballMessage(@NotNull Vec3 position, float radius, long seed) {
      Intrinsics.checkNotNullParameter(position, "position");
      super();
      this.position = position;
      this.radius = radius;
      this.seed = seed;
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   public final float getRadius() {
      return this.radius;
   }

   public final long getSeed() {
      return this.seed;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (this.valid()) {
         BlastRadiusDebug.record(new Vec3(this.position.x, this.position.y, this.position.z), this.radius);
         FireballPresentations.emit(this);
      }
   }

   public final boolean valid() {
      double var1 = this.position.x;
      if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
         var1 = this.position.y;
         if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
            var1 = this.position.z;
            if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
               float var5 = this.radius;
               if (!Float.isInfinite(var5) && !Float.isNaN(var5)) {
                  float var6 = this.radius;
                  if (0.01F <= var6 ? var6 <= 64.0F : false) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   @NotNull
   public final Vec3 component1() {
      return this.position;
   }

   public final float component2() {
      return this.radius;
   }

   public final long component3() {
      return this.seed;
   }

   @NotNull
   public final FireballMessage copy(@NotNull Vec3 position, float radius, long seed) {
      Intrinsics.checkNotNullParameter(position, "position");
      return new FireballMessage(position, radius, seed);
   }

   // $VF: synthetic method
   public static FireballMessage copy$default(FireballMessage var0, Vec3 var1, float var2, long var3, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.position;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.radius;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.seed;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "FireballMessage(position=" + this.position + ", radius=" + this.radius + ", seed=" + this.seed + ")";
   }

   @Override
   public int hashCode() {
      int result = this.position.hashCode();
      result = result * 31 + Float.hashCode(this.radius);
      return result * 31 + Long.hashCode(this.seed);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FireballMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else {
         return Float.compare(this.radius, var2.radius) != 0 ? false : this.seed == var2.seed;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FireballMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)Vec3Serializer.INSTANCE, self.position);
      output.encodeFloatElement(serialDesc, 1, self.radius);
      output.encodeLongElement(serialDesc, 2, self.seed);
   }

   // $VF: synthetic method
   public FireballMessage(int seen0, Vec3 position, float radius, long seed, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, FireballMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.position = position;
      this.radius = radius;
      this.seed = seed;
   }

   @JvmStatic
   public static final void send(@NotNull ServerLevel level, @NotNull Vec3 position, double radius) {
      Companion.send(level, position, radius);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FireballMessage> {
      @NotNull
      public static final FireballMessage.$serializer INSTANCE = new FireballMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FireballMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FireballMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FireballMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         Vec3 var6 = null;
         float var7 = 0.0F;
         long var8 = 0L;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         if (var10.decodeSequentially()) {
            var6 = (Vec3)var10.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vec3Serializer.INSTANCE, var6);
            var5 |= 1;
            var7 = var10.decodeFloatElement(var2, 1);
            var5 |= 2;
            var8 = var10.decodeLongElement(var2, 2);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var10.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (Vec3)var10.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vec3Serializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var10.decodeFloatElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var10.decodeLongElement(var2, 2);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new FireballMessage(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{Vec3Serializer.INSTANCE, FloatSerializer.INSTANCE, LongSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FireballMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FireballMessage", INSTANCE, 3
         );
         var0.addElement("position", false);
         var0.addElement("radius", false);
         var0.addElement("seed", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void send(@NotNull ServerLevel level, @NotNull Vec3 position, double radius) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(position, "position");
         if (BlastConfig.fireballVisible()) {
            FireballMessage message = new FireballMessage(position, RangesKt.coerceAtMost((float)radius, 64.0F), level.random.nextLong());
            if (message.valid()) {
               double range = BlastModel.fireballAudienceRange(radius);

               for (ServerPlayer player : level.players()) {
                  UUID var10000 = player.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
                  if (VehicleDeathEffects.allowsFullFx(var10000)) {
                     if (!(player.distanceToSqr(position) <= range * range)) {
                        Intrinsics.checkNotNull(player);
                        if (!FarTerrainServer.admitsEffect(player, position.x, position.z)) {
                           continue;
                        }
                     }

                     Intrinsics.checkNotNull(player);
                     MinecraftUtil.sendPacketTo((Player)player, message);
                  }
               }
            }
         }
      }

      @NotNull
      public final KSerializer<FireballMessage> serializer() {
         return (KSerializer<FireballMessage>)FireballMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
