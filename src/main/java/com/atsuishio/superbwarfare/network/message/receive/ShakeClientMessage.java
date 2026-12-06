package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleScreenEffects;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ShakeClientMessage extends ClientPacketPayload {
   @NotNull
   public static final ShakeClientMessage.Companion Companion = new ShakeClientMessage.Companion(null);
   private double time;
   private double radius;
   private double amplitude;
   private double x;
   private double y;
   private double z;
   @NotNull
   private final Lazy shakeStrength$delegate;

   public ShakeClientMessage(double time, double radius, double amplitude, double x, double y, double z) {
      this.time = time;
      this.radius = radius;
      this.amplitude = amplitude;
      this.x = x;
      this.y = y;
      this.z = z;
      this.shakeStrength$delegate = LazyKt.lazy(ShakeClientMessage::shakeStrength_delegate$lambda$0);
   }

   public final double getTime() {
      return this.time;
   }

   public final void setTime(double var1) {
      this.time = var1;
   }

   public final double getRadius() {
      return this.radius;
   }

   public final void setRadius(double var1) {
      this.radius = var1;
   }

   public final double getAmplitude() {
      return this.amplitude;
   }

   public final void setAmplitude(double var1) {
      this.amplitude = var1;
   }

   public final double getX() {
      return this.x;
   }

   public final void setX(double var1) {
      this.x = var1;
   }

   public final double getY() {
      return this.y;
   }

   public final void setY(double var1) {
      this.y = var1;
   }

   public final double getZ() {
      return this.z;
   }

   public final void setZ(double var1) {
      this.z = var1;
   }

   private final float getShakeStrength() {
      Lazy var1 = this.shakeStrength$delegate;
      return ((Number)var1.getValue()).floatValue();
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "this");
      LocalPlayer player = MinecraftUtil.getLocalPlayer();
      if (!MinecraftUtil.isNullOrSpector((Player)player)) {
         if (!(this.getShakeStrength() <= 0.0F)) {
            double distance = player.position().distanceTo(new Vec3(this.x, this.y, this.z));
            int delay$iv = (int)(distance / 17);
            int $i$f$queueClientWorkIfDelayed = 0;
            if (delay$iv > 0) {
               Mod.Companion.queueClientWork(delay$iv, () -> {
                  if (EliteDiagnostics.isClientEnabled()) {
                     long var10000 = player.level().getGameTime();
                     Object[] var2 = new Object[]{
                        "time", this.getTime(),
                        "radius", this.getRadius(),
                        "amplitude", this.getAmplitude(),
                        "scale", this.getShakeStrength(),
                        "x", this.x, "y", this.y, "z", this.z
                     };
                     EliteDiagnostics.recordClient(var10000, "fx.screen", "shake", var2);
                  }
                  ClientEventHandler.shakeTime = this.getTime();
                  ClientEventHandler.shakeRadius = this.getRadius();
                  ClientEventHandler.shakeAmplitude = this.getAmplitude() * (float)(Math.PI / 180.0) * this.getShakeStrength();
                  ClientEventHandler.shakePos[0] = this.x;
                  ClientEventHandler.shakePos[1] = this.y;
                  ClientEventHandler.shakePos[2] = this.z;
                  ClientEventHandler.shakeType = 2 * (Math.random() - 0.5);
               });
            } else {
               int $i$a$_queueClientWorkIfDelayed_ShakeClientMessage$handler$1 = 0;
               if (EliteDiagnostics.isClientEnabled()) {
                  long var10000 = player.level().getGameTime();
                  Object[] var8 = new Object[]{
                     "time",
                     this.getTime(),
                     "radius",
                     this.getRadius(),
                     "amplitude",
                     this.getAmplitude(),
                     "scale",
                     access$getShakeStrength(this),
                     "x",
                     this.getX(),
                     "y",
                     this.getY(),
                     "z",
                     this.getZ()
                  };
                  EliteDiagnostics.recordClient(var10000, "fx.screen", "shake", var8);
               }

               ClientEventHandler.shakeTime = this.getTime();
               ClientEventHandler.shakeRadius = this.getRadius();
               ClientEventHandler.shakeAmplitude = this.getAmplitude() * (float) (Math.PI / 180.0) * access$getShakeStrength(this);
               ClientEventHandler.shakePos[0] = this.getX();
               ClientEventHandler.shakePos[1] = this.getY();
               ClientEventHandler.shakePos[2] = this.getZ();
               ClientEventHandler.shakeType = 2 * (Math.random() - 0.5);
            }
         }
      }
   }

   public final double component1() {
      return this.time;
   }

   public final double component2() {
      return this.radius;
   }

   public final double component3() {
      return this.amplitude;
   }

   public final double component4() {
      return this.x;
   }

   public final double component5() {
      return this.y;
   }

   public final double component6() {
      return this.z;
   }

   @NotNull
   public final ShakeClientMessage copy(double time, double radius, double amplitude, double x, double y, double z) {
      return new ShakeClientMessage(time, radius, amplitude, x, y, z);
   }

   // $VF: synthetic method
   public static ShakeClientMessage copy$default(
      ShakeClientMessage var0, double var1, double var3, double var5, double var7, double var9, double var11, int var13, Object var14
   ) {
      if ((var13 & 1) != 0) {
         var1 = var0.time;
      }

      if ((var13 & 2) != 0) {
         var3 = var0.radius;
      }

      if ((var13 & 4) != 0) {
         var5 = var0.amplitude;
      }

      if ((var13 & 8) != 0) {
         var7 = var0.x;
      }

      if ((var13 & 16) != 0) {
         var9 = var0.y;
      }

      if ((var13 & 32) != 0) {
         var11 = var0.z;
      }

      return var0.copy(var1, var3, var5, var7, var9, var11);
   }

   @NotNull
   @Override
   public String toString() {
      return "ShakeClientMessage(time="
         + this.time
         + ", radius="
         + this.radius
         + ", amplitude="
         + this.amplitude
         + ", x="
         + this.x
         + ", y="
         + this.y
         + ", z="
         + this.z
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.time);
      result = result * 31 + Double.hashCode(this.radius);
      result = result * 31 + Double.hashCode(this.amplitude);
      result = result * 31 + Double.hashCode(this.x);
      result = result * 31 + Double.hashCode(this.y);
      return result * 31 + Double.hashCode(this.z);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ShakeClientMessage var2)) {
         return false;
      } else if (Double.compare(this.time, var2.time) != 0) {
         return false;
      } else if (Double.compare(this.radius, var2.radius) != 0) {
         return false;
      } else if (Double.compare(this.amplitude, var2.amplitude) != 0) {
         return false;
      } else if (Double.compare(this.x, var2.x) != 0) {
         return false;
      } else {
         return Double.compare(this.y, var2.y) != 0 ? false : Double.compare(this.z, var2.z) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ShakeClientMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeDoubleElement(serialDesc, 0, self.time);
      output.encodeDoubleElement(serialDesc, 1, self.radius);
      output.encodeDoubleElement(serialDesc, 2, self.amplitude);
      output.encodeDoubleElement(serialDesc, 3, self.x);
      output.encodeDoubleElement(serialDesc, 4, self.y);
      output.encodeDoubleElement(serialDesc, 5, self.z);
   }

   // $VF: synthetic method
   public ShakeClientMessage(
      int seen0, double time, double radius, double amplitude, double x, double y, double z, SerializationConstructorMarker serializationConstructorMarker
   ) {
      super();
      if (63 != (63 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 63, ShakeClientMessage.$serializer.INSTANCE.getDescriptor());
      }
      this.time = time;
      this.radius = radius;
      this.amplitude = amplitude;
      this.x = x;
      this.y = y;
      this.z = z;
      this.shakeStrength$delegate = LazyKt.lazy(ShakeClientMessage::_init_$lambda$2);
   }

   private static final float shakeStrength_delegate$lambda$0() {
      return ((Number)DisplayConfig.EXPLOSION_SCREEN_SHAKE.get()).intValue() / 100.0F;
   }

   private static final float _init_$lambda$2() {
      return ((Number)DisplayConfig.EXPLOSION_SCREEN_SHAKE.get()).intValue() / 100.0F;
   }

   @JvmStatic
   public static final void sendToNearbyPlayers(@NotNull Level level, double x, double y, double z, double sendRadius, double time, double amplitude) {
      Companion.sendToNearbyPlayers(level, x, y, z, sendRadius, time, amplitude);
   }

   @JvmStatic
   public static final void sendToNearbyPlayers(@NotNull Entity source, double sendRadius, double time, double amplitude) {
      Companion.sendToNearbyPlayers(source, sendRadius, time, amplitude);
   }

   // $VF: synthetic method
   public static final float access$getShakeStrength(ShakeClientMessage $this) {
      return $this.getShakeStrength();
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public static class $serializer implements GeneratedSerializer<ShakeClientMessage> {
      @NotNull
      public static final ShakeClientMessage.$serializer INSTANCE = new ShakeClientMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ShakeClientMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ShakeClientMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ShakeClientMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         double var6 = 0.0;
         double var8 = 0.0;
         double var10 = 0.0;
         double var12 = 0.0;
         double var14 = 0.0;
         double var16 = 0.0;
         CompositeDecoder var18 = decoder.beginStructure(var2);
         if (var18.decodeSequentially()) {
            var6 = var18.decodeDoubleElement(var2, 0);
            var5 |= 1;
            var8 = var18.decodeDoubleElement(var2, 1);
            var5 |= 2;
            var10 = var18.decodeDoubleElement(var2, 2);
            var5 |= 4;
            var12 = var18.decodeDoubleElement(var2, 3);
            var5 |= 8;
            var14 = var18.decodeDoubleElement(var2, 4);
            var5 |= 16;
            var16 = var18.decodeDoubleElement(var2, 5);
            var5 |= 32;
         } else {
            while (var3) {
               int var4 = var18.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var18.decodeDoubleElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var8 = var18.decodeDoubleElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var10 = var18.decodeDoubleElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var12 = var18.decodeDoubleElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var14 = var18.decodeDoubleElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var16 = var18.decodeDoubleElement(var2, 5);
                     var5 |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var18.endStructure(var2);
         return new ShakeClientMessage(var5, var6, var8, var10, var12, var14, var16, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }



      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage", INSTANCE, 6
         );
         var0.addElement("time", false);
         var0.addElement("radius", false);
         var0.addElement("amplitude", false);
         var0.addElement("x", false);
         var0.addElement("y", false);
         var0.addElement("z", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void sendToNearbyPlayers(@NotNull Level level, double x, double y, double z, double sendRadius, double time, double amplitude) {
         Intrinsics.checkNotNullParameter(level, "level");
         this.send(level, x, y, z, sendRadius, time, amplitude, null);
      }

      private final void send(Level level, double x, double y, double z, double sendRadius, double time, double amplitude, Entity source) {
         Vec3 center = new Vec3(x, y, z);

         for (ServerPlayer serverPlayer : level.getEntitiesOfClass(
            ServerPlayer.class, new AABB(center, center).inflate(sendRadius), _a0 -> ShakeClientMessage.Companion.send$lambda$0((ServerPlayer)_a0)
         )) {
            Intrinsics.checkNotNull(serverPlayer);
            if (VehicleScreenEffects.receives((Entity)serverPlayer, source)) {
               MinecraftUtil.sendPacket((Player)serverPlayer, new ShakeClientMessage(time, sendRadius, amplitude, x, y, z));
            }
         }
      }

      @JvmStatic
      public final void sendToNearbyPlayers(@NotNull Entity source, double sendRadius, double time, double amplitude) {
         Intrinsics.checkNotNullParameter(source, "source");
         if (!(sendRadius <= 0.0) && !(time <= 0.0) && !(amplitude <= 0.0)) {
            Level var10001 = source.level();
            Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
            this.send(var10001, source.getX(), source.getY(), source.getZ(), sendRadius, time, amplitude, source);
         }
      }

      @NotNull
      public final KSerializer<ShakeClientMessage> serializer() {
         return (KSerializer<ShakeClientMessage>)ShakeClientMessage.$serializer.INSTANCE;
      }

      private static final boolean send$lambda$0(ServerPlayer it) {
         return true;
      }

      private static final boolean send$lambda$1(Function1 $tmp0, Object p0) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Boolean)$tmp0.invoke(p0);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
