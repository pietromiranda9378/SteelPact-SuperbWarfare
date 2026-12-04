package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.effect.ShockwavePresentations;
import com.atsuishio.superbwarfare.api.vehicle.render.VehicleDeathEffects;
import com.atsuishio.superbwarfare.config.server.BlastConfig;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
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
import kotlinx.serialization.internal.IntSerializer;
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
public final class ShockwaveMessage extends ClientPacketPayload {
   @NotNull
   public static final ShockwaveMessage.Companion Companion = new ShockwaveMessage.Companion(null);
   @NotNull
   private final Vec3 position;
   private final float fromRadius;
   private final float toRadius;
   private final int durationTicks;
   private final int maxParticles;
   private final long seed;
   public static final float MAX_RADIUS = 512.0F;
   private static final double AUDIENCE_RANGE = 512.0;

   public ShockwaveMessage(@NotNull Vec3 position, float fromRadius, float toRadius, int durationTicks, int maxParticles, long seed) {
      Intrinsics.checkNotNullParameter(position, "position");
      super();
      this.position = position;
      this.fromRadius = fromRadius;
      this.toRadius = toRadius;
      this.durationTicks = durationTicks;
      this.maxParticles = maxParticles;
      this.seed = seed;
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   public final float getFromRadius() {
      return this.fromRadius;
   }

   public final float getToRadius() {
      return this.toRadius;
   }

   public final int getDurationTicks() {
      return this.durationTicks;
   }

   public final int getMaxParticles() {
      return this.maxParticles;
   }

   public final long getSeed() {
      return this.seed;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (this.valid()) {
         ShockwavePresentations.emit(this);
      }
   }

   public final boolean valid() {
      double var1 = this.position.x;
      if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
         var1 = this.position.y;
         if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
            var1 = this.position.z;
            if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
               float var5 = this.fromRadius;
               if (!Float.isInfinite(var5) && !Float.isNaN(var5)) {
                  float var6 = this.toRadius;
                  if (!Float.isInfinite(var6) && !Float.isNaN(var6) && this.fromRadius >= 0.0F) {
                     float var7 = this.toRadius;
                     if ((0.1F <= var7 ? var7 <= 512.0F : false) && this.fromRadius <= this.toRadius) {
                        int var8 = this.durationTicks;
                        if (1 <= var8 ? var8 < 201 : false) {
                           int var9 = this.maxParticles;
                           if (1 <= var9 ? var9 < 4001 : false) {
                              return true;
                           }
                        }
                     }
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
      return this.fromRadius;
   }

   public final float component3() {
      return this.toRadius;
   }

   public final int component4() {
      return this.durationTicks;
   }

   public final int component5() {
      return this.maxParticles;
   }

   public final long component6() {
      return this.seed;
   }

   @NotNull
   public final ShockwaveMessage copy(@NotNull Vec3 position, float fromRadius, float toRadius, int durationTicks, int maxParticles, long seed) {
      Intrinsics.checkNotNullParameter(position, "position");
      return new ShockwaveMessage(position, fromRadius, toRadius, durationTicks, maxParticles, seed);
   }

   // $VF: synthetic method
   public static ShockwaveMessage copy$default(ShockwaveMessage var0, Vec3 var1, float var2, float var3, int var4, int var5, long var6, int var8, Object var9) {
      if ((var8 & 1) != 0) {
         var1 = var0.position;
      }

      if ((var8 & 2) != 0) {
         var2 = var0.fromRadius;
      }

      if ((var8 & 4) != 0) {
         var3 = var0.toRadius;
      }

      if ((var8 & 8) != 0) {
         var4 = var0.durationTicks;
      }

      if ((var8 & 16) != 0) {
         var5 = var0.maxParticles;
      }

      if ((var8 & 32) != 0) {
         var6 = var0.seed;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "ShockwaveMessage(position="
         + this.position
         + ", fromRadius="
         + this.fromRadius
         + ", toRadius="
         + this.toRadius
         + ", durationTicks="
         + this.durationTicks
         + ", maxParticles="
         + this.maxParticles
         + ", seed="
         + this.seed
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.position.hashCode();
      result = result * 31 + Float.hashCode(this.fromRadius);
      result = result * 31 + Float.hashCode(this.toRadius);
      result = result * 31 + Integer.hashCode(this.durationTicks);
      result = result * 31 + Integer.hashCode(this.maxParticles);
      return result * 31 + Long.hashCode(this.seed);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ShockwaveMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else if (Float.compare(this.fromRadius, var2.fromRadius) != 0) {
         return false;
      } else if (Float.compare(this.toRadius, var2.toRadius) != 0) {
         return false;
      } else if (this.durationTicks != var2.durationTicks) {
         return false;
      } else {
         return this.maxParticles != var2.maxParticles ? false : this.seed == var2.seed;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ShockwaveMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)Vec3Serializer.INSTANCE, self.position);
      output.encodeFloatElement(serialDesc, 1, self.fromRadius);
      output.encodeFloatElement(serialDesc, 2, self.toRadius);
      output.encodeIntElement(serialDesc, 3, self.durationTicks);
      output.encodeIntElement(serialDesc, 4, self.maxParticles);
      output.encodeLongElement(serialDesc, 5, self.seed);
   }

   // $VF: synthetic method
   public ShockwaveMessage(
      int seen0,
      Vec3 position,
      float fromRadius,
      float toRadius,
      int durationTicks,
      int maxParticles,
      long seed,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (63 != (63 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 63, ShockwaveMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.position = position;
      this.fromRadius = fromRadius;
      this.toRadius = toRadius;
      this.durationTicks = durationTicks;
      this.maxParticles = maxParticles;
      this.seed = seed;
   }

   @JvmStatic
   public static final void send(@NotNull ServerLevel level, @NotNull Vec3 position, @NotNull TntBlast.Plan plan) {
      Companion.send(level, position, plan);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ShockwaveMessage> {
      @NotNull
      public static final ShockwaveMessage.$serializer INSTANCE = new ShockwaveMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ShockwaveMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ShockwaveMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ShockwaveMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         Vec3 var6 = null;
         float var7 = 0.0F;
         float var8 = 0.0F;
         int var9 = 0;
         int var10 = 0;
         long var11 = 0L;
         CompositeDecoder var13 = decoder.beginStructure(var2);
         if (var13.decodeSequentially()) {
            var6 = (Vec3)var13.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vec3Serializer.INSTANCE, var6);
            var5 |= 1;
            var7 = var13.decodeFloatElement(var2, 1);
            var5 |= 2;
            var8 = var13.decodeFloatElement(var2, 2);
            var5 |= 4;
            var9 = var13.decodeIntElement(var2, 3);
            var5 |= 8;
            var10 = var13.decodeIntElement(var2, 4);
            var5 |= 16;
            var11 = var13.decodeLongElement(var2, 5);
            var5 |= 32;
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
                     var7 = var13.decodeFloatElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var13.decodeFloatElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var13.decodeIntElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var13.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var13.decodeLongElement(var2, 5);
                     var5 |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var13.endStructure(var2);
         return new ShockwaveMessage(var5, var6, var7, var8, var9, var10, var11, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            Vec3Serializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            LongSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ShockwaveMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ShockwaveMessage", INSTANCE, 6
         );
         var0.addElement("position", false);
         var0.addElement("fromRadius", false);
         var0.addElement("toRadius", false);
         var0.addElement("durationTicks", false);
         var0.addElement("maxParticles", false);
         var0.addElement("seed", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void send(@NotNull ServerLevel level, @NotNull Vec3 position, @NotNull TntBlast.Plan plan) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(plan, "plan");
         int budget = BlastConfig.shockwaveMaxParticles();
         if (budget > 0) {
            ShockwaveMessage message = new ShockwaveMessage(
               position,
               (float)plan.getRadii().getFireball(),
               RangesKt.coerceAtMost((float)plan.getRadii().getModerate(), 512.0F),
               BlastConfig.shockwaveDurationTicks(),
               RangesKt.coerceAtMost(budget, 4000),
               level.random.nextLong()
            );
            if (message.valid()) {
               double range = 512.0 + message.getToRadius();

               for (ServerPlayer player : level.players()) {
                  UUID var10000 = player.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
                  if (VehicleDeathEffects.allowsFullFx(var10000) && player.distanceToSqr(position) <= range * range) {
                     Intrinsics.checkNotNull(player);
                     MinecraftUtil.sendPacketTo((Player)player, message);
                  }
               }
            }
         }
      }

      @NotNull
      public final KSerializer<ShockwaveMessage> serializer() {
         return (KSerializer<ShockwaveMessage>)ShockwaveMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
