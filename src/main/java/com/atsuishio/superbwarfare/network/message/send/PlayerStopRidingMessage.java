package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.VehicleDismountRequestHandler;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.network.VehicleDismountEdge;
import com.atsuishio.superbwarfare.network.VehicleDismountServer;
import com.atsuishio.superbwarfare.network.message.receive.ClientSetMotionMessage;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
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
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@Serializable
public final class PlayerStopRidingMessage extends ServerPacketPayload {
   @NotNull
   public static final PlayerStopRidingMessage.Companion Companion = new PlayerStopRidingMessage.Companion(null);
   private final int vehicleId;
   @NotNull
   private final UUID vehicleUuid;
   @NotNull
   private final ResourceLocation dimension;
   private final int seatIndex;
   @NotNull
   private final VehicleDismountEdge edge;
   private final long sequence;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public PlayerStopRidingMessage(
      int vehicleId, @NotNull UUID vehicleUuid, @NotNull ResourceLocation dimension, int seatIndex, @NotNull VehicleDismountEdge edge, long sequence
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(edge, "edge");
      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.seatIndex = seatIndex;
      this.edge = edge;
      this.sequence = sequence;
   }

   public final int getVehicleId() {
      return this.vehicleId;
   }

   @NotNull
   public final UUID getVehicleUuid() {
      return this.vehicleUuid;
   }

   @NotNull
   public final ResourceLocation getDimension() {
      return this.dimension;
   }

   public final int getSeatIndex() {
      return this.seatIndex;
   }

   @NotNull
   public final VehicleDismountEdge getEdge() {
      return this.edge;
   }

   public final long getSequence() {
      return this.sequence;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      if (VehicleDismountServer.admit(player, this)) {
         Entity vec = player.getVehicle();
         VehicleEntity var10000 = vec instanceof VehicleEntity ? (VehicleEntity)vec : null;
         if ((vec instanceof VehicleEntity ? (VehicleEntity)vec : null) != null) {
            VehicleEntity vehicle = var10000;
            if (vehicle instanceof VehicleDismountRequestHandler && ((VehicleDismountRequestHandler)vehicle).handlePlayerDismountRequest(player)) {
               player.setJumping(false);
            } else {
               boolean ejection = !vehicle.onGround() && vehicle.allowEjection(vehicle.getSeatIndex((Entity)player));
               if (ejection) {
                  Vec3 vecx = vehicle.getEjectionMovement((LivingEntity)player, vehicle.getTagSeatIndex((Entity)player));
                  Vec3 pos = vehicle.getEjectionPosition((LivingEntity)player, vehicle.getTagSeatIndex((Entity)player));
                  Level level = player.level();
                  level.playSound(
                     null, player.getX(), player.getY(), player.getZ(), (SoundEvent)ModSounds.MEDIUM_ROCKET_FIRE.get(), SoundSource.PLAYERS, 4.0F, 1.0F
                  );
                  if (level instanceof ServerLevel) {
                     for (int p = 0; p < 8; p++) {
                        Vec3 pPos = player.position().add(vecx.scale(p * 0.5));
                        ServerLevel var11 = (ServerLevel)level;
                        SimpleParticleType var10001 = ParticleTypes.CLOUD;
                        Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
                        ParticleTool.sendParticle(var11, (ParticleOptions)var10001, pPos.x, pPos.y, pPos.z, 10, 0.5, 0.5, 0.5, 0.05, true);
                        ServerLevel var12 = (ServerLevel)level;
                        var10001 = ParticleTypes.FLAME;
                        Intrinsics.checkNotNullExpressionValue(ParticleTypes.FLAME, "FLAME");
                        ParticleTool.sendParticle(var12, (ParticleOptions)var10001, pPos.x, pPos.y, pPos.z, 20, 0.5, 0.5, 0.5, 0.05, true);
                        ServerLevel var13 = (ServerLevel)level;
                        var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
                        Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
                        ParticleTool.sendParticle(var13, (ParticleOptions)var10001, pPos.x, pPos.y, pPos.z, 15, 0.5, 0.5, 0.5, 0.05, true);
                     }
                  }

                  Mod.Companion.queueServerWork(1, PlayerStopRidingMessage::handler$lambda$0);
               }

               player.stopRiding();
               player.setJumping(false);
               player.addEffect(new MobEffectInstance((MobEffect)ModMobEffects.STRIKE_PROTECTION.get(), 10, 0, false, false), (Entity)player);
            }
         }
      }
   }

   public final int component1() {
      return this.vehicleId;
   }

   @NotNull
   public final UUID component2() {
      return this.vehicleUuid;
   }

   @NotNull
   public final ResourceLocation component3() {
      return this.dimension;
   }

   public final int component4() {
      return this.seatIndex;
   }

   @NotNull
   public final VehicleDismountEdge component5() {
      return this.edge;
   }

   public final long component6() {
      return this.sequence;
   }

   @NotNull
   public final PlayerStopRidingMessage copy(
      int vehicleId, @NotNull UUID vehicleUuid, @NotNull ResourceLocation dimension, int seatIndex, @NotNull VehicleDismountEdge edge, long sequence
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(edge, "edge");
      return new PlayerStopRidingMessage(vehicleId, vehicleUuid, dimension, seatIndex, edge, sequence);
   }

   // $VF: synthetic method
   public static PlayerStopRidingMessage copy$default(
      PlayerStopRidingMessage var0, int var1, UUID var2, ResourceLocation var3, int var4, VehicleDismountEdge var5, long var6, int var8, Object var9
   ) {
      if ((var8 & 1) != 0) {
         var1 = var0.vehicleId;
      }

      if ((var8 & 2) != 0) {
         var2 = var0.vehicleUuid;
      }

      if ((var8 & 4) != 0) {
         var3 = var0.dimension;
      }

      if ((var8 & 8) != 0) {
         var4 = var0.seatIndex;
      }

      if ((var8 & 16) != 0) {
         var5 = var0.edge;
      }

      if ((var8 & 32) != 0) {
         var6 = var0.sequence;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "PlayerStopRidingMessage(vehicleId="
         + this.vehicleId
         + ", vehicleUuid="
         + this.vehicleUuid
         + ", dimension="
         + this.dimension
         + ", seatIndex="
         + this.seatIndex
         + ", edge="
         + this.edge
         + ", sequence="
         + this.sequence
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.vehicleId);
      result = result * 31 + this.vehicleUuid.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Integer.hashCode(this.seatIndex);
      result = result * 31 + this.edge.hashCode();
      return result * 31 + Long.hashCode(this.sequence);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PlayerStopRidingMessage var2)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.seatIndex != var2.seatIndex) {
         return false;
      } else {
         return this.edge != var2.edge ? false : this.sequence == var2.sequence;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(PlayerStopRidingMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeIntElement(serialDesc, 0, self.vehicleId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.vehicleUuid);
      output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dimension);
      output.encodeIntElement(serialDesc, 3, self.seatIndex);
      output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)var3[4], self.edge);
      output.encodeLongElement(serialDesc, 5, self.sequence);
   }

   // $VF: synthetic method
   public PlayerStopRidingMessage(
      int seen0,
      int vehicleId,
      UUID vehicleUuid,
      ResourceLocation dimension,
      int seatIndex,
      VehicleDismountEdge edge,
      long sequence,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (63 != (63 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 63, PlayerStopRidingMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.seatIndex = seatIndex;
      this.edge = edge;
      this.sequence = sequence;
   }

   private static final void handler$lambda$0(ServerPlayer $player, Level $level, Vec3 $vec, Vec3 $pos) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($vec, "$vec");
      Intrinsics.checkNotNullParameter($pos, "$pos");
      if ($player.isAlive() && !$player.isRemoved() && $player.level() == $level && !$player.isPassenger()) {
         Player var10000 = (Player)$player;
         Vector3f var10003 = $vec.toVector3f();
         Intrinsics.checkNotNullExpressionValue(var10003, "toVector3f(...)");
         Vector3f var10004 = $pos.toVector3f();
         Intrinsics.checkNotNullExpressionValue(var10004, "toVector3f(...)");
         MinecraftUtil.sendPacket(var10000, new ClientSetMotionMessage(var10003, var10004));
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null,
         null,
         null,
         null,
         EnumsKt.createSimpleEnumSerializer("com.atsuishio.superbwarfare.network.VehicleDismountEdge", VehicleDismountEdge.values()),
         null
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<PlayerStopRidingMessage> {
      @NotNull
      public static final PlayerStopRidingMessage.$serializer INSTANCE = new PlayerStopRidingMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull PlayerStopRidingMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         PlayerStopRidingMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final PlayerStopRidingMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         UUID var7 = null;
         ResourceLocation var8 = null;
         int var9 = 0;
         VehicleDismountEdge var10 = null;
         long var11 = 0L;
         CompositeDecoder var13 = decoder.beginStructure(var2);
         KSerializer[] var14 = PlayerStopRidingMessage.$childSerializers;
         if (var13.decodeSequentially()) {
            var6 = var13.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (UUID)var13.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var13.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = var13.decodeIntElement(var2, 3);
            var5 |= 8;
            var10 = (VehicleDismountEdge)var13.decodeSerializableElement(var2, 4, (DeserializationStrategy)var14[4], var10);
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
                     var6 = var13.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (UUID)var13.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (ResourceLocation)var13.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var13.decodeIntElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (VehicleDismountEdge)var13.decodeSerializableElement(var2, 4, (DeserializationStrategy)var14[4], var10);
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
         return new PlayerStopRidingMessage(var5, var6, var7, var8, var9, var10, var11, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = PlayerStopRidingMessage.$childSerializers;
         return new KSerializer[]{
            IntSerializer.INSTANCE, UUIDSerializer.INSTANCE, ResourceLocationSerializer.INSTANCE, IntSerializer.INSTANCE, var1[4], LongSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (PlayerStopRidingMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.PlayerStopRidingMessage", INSTANCE, 6
         );
         var0.addElement("vehicleId", false);
         var0.addElement("vehicleUuid", false);
         var0.addElement("dimension", false);
         var0.addElement("seatIndex", false);
         var0.addElement("edge", false);
         var0.addElement("sequence", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<PlayerStopRidingMessage> serializer() {
         return (KSerializer<PlayerStopRidingMessage>)PlayerStopRidingMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
