package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FlightRoundStateMessage extends ClientPacketPayload {
   @NotNull
   public static final FlightRoundStateMessage.Companion Companion = new FlightRoundStateMessage.Companion(null);
   @NotNull
   private final UUID projectileId;
   @NotNull
   private final UUID sourceId;
   private final double serverTime;
   @NotNull
   private final Vec3 position;
   @NotNull
   private final Vec3 velocity;
   private final boolean terminal;
   private final double simulationAge;
   private final boolean held;
   private final boolean impact;

   public FlightRoundStateMessage(
      @NotNull UUID projectileId,
      @NotNull UUID sourceId,
      double serverTime,
      @NotNull Vec3 position,
      @NotNull Vec3 velocity,
      boolean terminal,
      double simulationAge,
      boolean held,
      boolean impact
   ) {
      boolean var10000;
      label125: {
         Intrinsics.checkNotNullParameter(projectileId, "projectileId");
         Intrinsics.checkNotNullParameter(sourceId, "sourceId");
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         super();
         this.projectileId = projectileId;
         this.sourceId = sourceId;
         this.serverTime = serverTime;
         this.position = position;
         this.velocity = velocity;
         this.terminal = terminal;
         this.simulationAge = simulationAge;
         this.held = held;
         this.impact = impact;
         double var12 = this.serverTime;
         if (!Double.isInfinite(var12) && !Double.isNaN(var12) && this.serverTime >= 0.0) {
            var12 = this.simulationAge;
            if (!Double.isInfinite(var12) && !Double.isNaN(var12)) {
               var12 = this.simulationAge;
               if (0.0 <= var12 ? var12 <= 12001.0 : false) {
                  var10000 = true;
                  break label125;
               }
            }
         }

         var10000 = false;
      }

      if (!var10000) {
         String var23 = "Failed requirement.";
         throw new IllegalArgumentException(var23.toString());
      } else {
         label106: {
            double var16 = this.position.x;
            if (!Double.isInfinite(var16) && !Double.isNaN(var16)) {
               var16 = this.position.y;
               if (!Double.isInfinite(var16) && !Double.isNaN(var16)) {
                  var16 = this.position.z;
                  if (!Double.isInfinite(var16) && !Double.isNaN(var16)) {
                     var10000 = true;
                     break label106;
                  }
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            String var22 = "Failed requirement.";
            throw new IllegalArgumentException(var22.toString());
         } else {
            label84: {
               double var19 = this.velocity.x;
               if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                  var19 = this.velocity.y;
                  if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                     var19 = this.velocity.z;
                     if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                        var10000 = true;
                        break label84;
                     }
                  }
               }

               var10000 = false;
            }

            if (!var10000) {
               String var13 = "Failed requirement.";
               throw new IllegalArgumentException(var13.toString());
            }
         }
      }
   }

   // $VF: synthetic method
   public FlightRoundStateMessage(
      UUID var1,
      UUID var2,
      double var3,
      Vec3 var5,
      Vec3 var6,
      boolean var7,
      double var8,
      boolean var10,
      boolean var11,
      int var12,
      DefaultConstructorMarker var13
   ) {
      if ((var12 & 128) != 0) {
         var10 = false;
      }

      if ((var12 & 256) != 0) {
         var11 = false;
      }

      this(var1, var2, var3, var5, var6, var7, var8, var10, var11);
   }

   @NotNull
   public final UUID getProjectileId() {
      return this.projectileId;
   }

   @NotNull
   public final UUID getSourceId() {
      return this.sourceId;
   }

   public final double getServerTime() {
      return this.serverTime;
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   @NotNull
   public final Vec3 getVelocity() {
      return this.velocity;
   }

   public final boolean getTerminal() {
      return this.terminal;
   }

   public final double getSimulationAge() {
      return this.simulationAge;
   }

   public final boolean getHeld() {
      return this.held;
   }

   public final boolean getImpact() {
      return this.impact;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FlightRoundVisuals.receive(this);
   }

   @NotNull
   public final UUID component1() {
      return this.projectileId;
   }

   @NotNull
   public final UUID component2() {
      return this.sourceId;
   }

   public final double component3() {
      return this.serverTime;
   }

   @NotNull
   public final Vec3 component4() {
      return this.position;
   }

   @NotNull
   public final Vec3 component5() {
      return this.velocity;
   }

   public final boolean component6() {
      return this.terminal;
   }

   public final double component7() {
      return this.simulationAge;
   }

   public final boolean component8() {
      return this.held;
   }

   public final boolean component9() {
      return this.impact;
   }

   @NotNull
   public final FlightRoundStateMessage copy(
      @NotNull UUID projectileId,
      @NotNull UUID sourceId,
      double serverTime,
      @NotNull Vec3 position,
      @NotNull Vec3 velocity,
      boolean terminal,
      double simulationAge,
      boolean held,
      boolean impact
   ) {
      Intrinsics.checkNotNullParameter(projectileId, "projectileId");
      Intrinsics.checkNotNullParameter(sourceId, "sourceId");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      return new FlightRoundStateMessage(projectileId, sourceId, serverTime, position, velocity, terminal, simulationAge, held, impact);
   }

   // $VF: synthetic method
   public static FlightRoundStateMessage copy$default(
      FlightRoundStateMessage var0,
      UUID var1,
      UUID var2,
      double var3,
      Vec3 var5,
      Vec3 var6,
      boolean var7,
      double var8,
      boolean var10,
      boolean var11,
      int var12,
      Object var13
   ) {
      if ((var12 & 1) != 0) {
         var1 = var0.projectileId;
      }

      if ((var12 & 2) != 0) {
         var2 = var0.sourceId;
      }

      if ((var12 & 4) != 0) {
         var3 = var0.serverTime;
      }

      if ((var12 & 8) != 0) {
         var5 = var0.position;
      }

      if ((var12 & 16) != 0) {
         var6 = var0.velocity;
      }

      if ((var12 & 32) != 0) {
         var7 = var0.terminal;
      }

      if ((var12 & 64) != 0) {
         var8 = var0.simulationAge;
      }

      if ((var12 & 128) != 0) {
         var10 = var0.held;
      }

      if ((var12 & 256) != 0) {
         var11 = var0.impact;
      }

      return var0.copy(var1, var2, var3, var5, var6, var7, var8, var10, var11);
   }

   @NotNull
   @Override
   public String toString() {
      return "FlightRoundStateMessage(projectileId="
         + this.projectileId
         + ", sourceId="
         + this.sourceId
         + ", serverTime="
         + this.serverTime
         + ", position="
         + this.position
         + ", velocity="
         + this.velocity
         + ", terminal="
         + this.terminal
         + ", simulationAge="
         + this.simulationAge
         + ", held="
         + this.held
         + ", impact="
         + this.impact
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.projectileId.hashCode();
      result = result * 31 + this.sourceId.hashCode();
      result = result * 31 + Double.hashCode(this.serverTime);
      result = result * 31 + this.position.hashCode();
      result = result * 31 + this.velocity.hashCode();
      result = result * 31 + Boolean.hashCode(this.terminal);
      result = result * 31 + Double.hashCode(this.simulationAge);
      result = result * 31 + Boolean.hashCode(this.held);
      return result * 31 + Boolean.hashCode(this.impact);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FlightRoundStateMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.projectileId, var2.projectileId)) {
         return false;
      } else if (!Intrinsics.areEqual(this.sourceId, var2.sourceId)) {
         return false;
      } else if (Double.compare(this.serverTime, var2.serverTime) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else if (!Intrinsics.areEqual(this.velocity, var2.velocity)) {
         return false;
      } else if (this.terminal != var2.terminal) {
         return false;
      } else if (Double.compare(this.simulationAge, var2.simulationAge) != 0) {
         return false;
      } else {
         return this.held != var2.held ? false : this.impact == var2.impact;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FlightRoundStateMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)UUIDSerializer.INSTANCE, self.projectileId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.sourceId);
      output.encodeDoubleElement(serialDesc, 2, self.serverTime);
      output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)Vec3Serializer.INSTANCE, self.position);
      output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)Vec3Serializer.INSTANCE, self.velocity);
      output.encodeBooleanElement(serialDesc, 5, self.terminal);
      output.encodeDoubleElement(serialDesc, 6, self.simulationAge);
      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : self.held) {
         output.encodeBooleanElement(serialDesc, 7, self.held);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : self.impact) {
         output.encodeBooleanElement(serialDesc, 8, self.impact);
      }
   }

   // $VF: synthetic method
   public FlightRoundStateMessage(
      int seen0,
      UUID projectileId,
      UUID sourceId,
      double serverTime,
      Vec3 position,
      Vec3 velocity,
      boolean terminal,
      double simulationAge,
      boolean held,
      boolean impact,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (127 != (127 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 127, FlightRoundStateMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.projectileId = projectileId;
      this.sourceId = sourceId;
      this.serverTime = serverTime;
      this.position = position;
      this.velocity = velocity;
      this.terminal = terminal;
      this.simulationAge = simulationAge;
      if ((seen0 & 128) == 0) {
         this.held = false;
      } else {
         this.held = held;
      }

      if ((seen0 & 256) == 0) {
         this.impact = false;
      } else {
         this.impact = impact;
      }

      boolean var10000;
      label136: {
         double var14 = this.serverTime;
         if (!Double.isInfinite(var14) && !Double.isNaN(var14) && this.serverTime >= 0.0) {
            var14 = this.simulationAge;
            if (!Double.isInfinite(var14) && !Double.isNaN(var14)) {
               var14 = this.simulationAge;
               if (0.0 <= var14 ? var14 <= 12001.0 : false) {
                  var10000 = true;
                  break label136;
               }
            }
         }

         var10000 = false;
      }

      if (!var10000) {
         String var25 = "Failed requirement.";
         throw new IllegalArgumentException(var25.toString());
      } else {
         label117: {
            double var18 = this.position.x;
            if (!Double.isInfinite(var18) && !Double.isNaN(var18)) {
               var18 = this.position.y;
               if (!Double.isInfinite(var18) && !Double.isNaN(var18)) {
                  var18 = this.position.z;
                  if (!Double.isInfinite(var18) && !Double.isNaN(var18)) {
                     var10000 = true;
                     break label117;
                  }
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            String var24 = "Failed requirement.";
            throw new IllegalArgumentException(var24.toString());
         } else {
            label95: {
               double var21 = this.velocity.x;
               if (!Double.isInfinite(var21) && !Double.isNaN(var21)) {
                  var21 = this.velocity.y;
                  if (!Double.isInfinite(var21) && !Double.isNaN(var21)) {
                     var21 = this.velocity.z;
                     if (!Double.isInfinite(var21) && !Double.isNaN(var21)) {
                        var10000 = true;
                        break label95;
                     }
                  }
               }

               var10000 = false;
            }

            if (!var10000) {
               String var15 = "Failed requirement.";
               throw new IllegalArgumentException(var15.toString());
            }
         }
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FlightRoundStateMessage> {
      @NotNull
      public static final FlightRoundStateMessage.$serializer INSTANCE = new FlightRoundStateMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FlightRoundStateMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FlightRoundStateMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FlightRoundStateMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         UUID var6 = null;
         UUID var7 = null;
         double var8 = 0.0;
         Vec3 var10 = null;
         Vec3 var11 = null;
         boolean var12 = false;
         double var13 = 0.0;
         boolean var15 = false;
         boolean var16 = false;
         CompositeDecoder var17 = decoder.beginStructure(var2);
         if (var17.decodeSequentially()) {
            var6 = (UUID)var17.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (UUID)var17.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = var17.decodeDoubleElement(var2, 2);
            var5 |= 4;
            var10 = (Vec3)var17.decodeSerializableElement(var2, 3, (DeserializationStrategy)Vec3Serializer.INSTANCE, var10);
            var5 |= 8;
            var11 = (Vec3)var17.decodeSerializableElement(var2, 4, (DeserializationStrategy)Vec3Serializer.INSTANCE, var11);
            var5 |= 16;
            var12 = var17.decodeBooleanElement(var2, 5);
            var5 |= 32;
            var13 = var17.decodeDoubleElement(var2, 6);
            var5 |= 64;
            var15 = var17.decodeBooleanElement(var2, 7);
            var5 |= 128;
            var16 = var17.decodeBooleanElement(var2, 8);
            var5 |= 256;
         } else {
            while (var3) {
               int var4 = var17.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (UUID)var17.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (UUID)var17.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var17.decodeDoubleElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var10 = (Vec3)var17.decodeSerializableElement(var2, 3, (DeserializationStrategy)Vec3Serializer.INSTANCE, var10);
                     var5 |= 8;
                     break;
                  case 4:
                     var11 = (Vec3)var17.decodeSerializableElement(var2, 4, (DeserializationStrategy)Vec3Serializer.INSTANCE, var11);
                     var5 |= 16;
                     break;
                  case 5:
                     var12 = var17.decodeBooleanElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var13 = var17.decodeDoubleElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var15 = var17.decodeBooleanElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var16 = var17.decodeBooleanElement(var2, 8);
                     var5 |= 256;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var17.endStructure(var2);
         return new FlightRoundStateMessage(var5, var6, var7, var8, var10, var11, var12, var13, var15, var16, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            UUIDSerializer.INSTANCE,
            UUIDSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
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
         this.serialize(encoder, (FlightRoundStateMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FlightRoundStateMessage", INSTANCE, 9
         );
         var0.addElement("projectileId", false);
         var0.addElement("sourceId", false);
         var0.addElement("serverTime", false);
         var0.addElement("position", false);
         var0.addElement("velocity", false);
         var0.addElement("terminal", false);
         var0.addElement("simulationAge", false);
         var0.addElement("held", true);
         var0.addElement("impact", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FlightRoundStateMessage> serializer() {
         return (KSerializer<FlightRoundStateMessage>)FlightRoundStateMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
