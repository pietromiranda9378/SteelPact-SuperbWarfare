package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity;
import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class RadarSetTargetMessage extends ServerPacketPayload {
   @NotNull
   public static final RadarSetTargetMessage.Companion Companion = new RadarSetTargetMessage.Companion(null);
   @NotNull
   private final UUID target;

   public RadarSetTargetMessage(@NotNull UUID target) {
      Intrinsics.checkNotNullParameter(target, "target");
      super();
      this.target = target;
   }

   @NotNull
   public final UUID getTarget() {
      return this.target;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      AbstractContainerMenu var4 = player.containerMenu;
      FuMO25Menu var10000 = var4 instanceof FuMO25Menu ? (FuMO25Menu)var4 : null;
      if ((var4 instanceof FuMO25Menu ? (FuMO25Menu)var4 : null) != null) {
         FuMO25Menu menu = var10000;
         if (menu.stillValid((Player)player)) {
            menu.getSelfPos().ifPresent(RadarSetTargetMessage::handler$lambda$3);
         }
      }
   }

   @NotNull
   public final UUID component1() {
      return this.target;
   }

   @NotNull
   public final RadarSetTargetMessage copy(@NotNull UUID target) {
      Intrinsics.checkNotNullParameter(target, "target");
      return new RadarSetTargetMessage(target);
   }

   // $VF: synthetic method
   public static RadarSetTargetMessage copy$default(RadarSetTargetMessage var0, UUID var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.target;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "RadarSetTargetMessage(target=" + this.target + ")";
   }

   @Override
   public int hashCode() {
      return this.target.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof RadarSetTargetMessage var2) ? false : Intrinsics.areEqual(this.target, var2.target);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(RadarSetTargetMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)UUIDSerializer.INSTANCE, self.target);
   }

   // $VF: synthetic method
   public RadarSetTargetMessage(int seen0, UUID target, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, RadarSetTargetMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.target = target;
   }

   private static final boolean handler$lambda$2$lambda$0(ServerPlayer $player, AutoAimableEntity it) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getOwner() == $player && it.distanceTo((Entity)$player) <= 24.0F;
   }

   private static final Unit handler$lambda$2(ServerPlayer $player, RadarSetTargetMessage this$0, BlockPos it) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      Level var10000 = $player.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      Iterable var11 = EntityFindUtil.getEntities(var10000).getAll();
      Intrinsics.checkNotNullExpressionValue(var11, "getAll(...)");
      Sequence $this$forEach$iv = CollectionsKt.asSequence(var11);
      int $i$f$filterIsInstance = 0;
      Sequence var12 = SequencesKt.filter($this$forEach$iv, RadarSetTargetMessage$handler$lambda$2$$inlined$filterIsInstance$1.INSTANCE);
      Intrinsics.checkNotNull(
         var12, "null cannot be cast to non-null type kotlin.sequences.Sequence<R of kotlin.sequences.SequencesKt___SequencesKt.filterIsInstance>"
      );
      $this$forEach$iv = SequencesKt.filter(var12, RadarSetTargetMessage::handler$lambda$2$lambda$0);
      $i$f$filterIsInstance = 0;

      for (Object element$iv : $this$forEach$iv) {
         AutoAimableEntity itx = (AutoAimableEntity)element$iv;
         int $i$a$_forEach_RadarSetTargetMessage$handler$1$2 = 0;
         itx.setTargetUUID(this$0.target.toString());
      }

      return Unit.INSTANCE;
   }

   private static final void handler$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<RadarSetTargetMessage> {
      @NotNull
      public static final RadarSetTargetMessage.$serializer INSTANCE = new RadarSetTargetMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull RadarSetTargetMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         RadarSetTargetMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final RadarSetTargetMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         UUID var6 = null;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = (UUID)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (UUID)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new RadarSetTargetMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{UUIDSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (RadarSetTargetMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.RadarSetTargetMessage", INSTANCE, 1
         );
         var0.addElement("target", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<RadarSetTargetMessage> serializer() {
         return (KSerializer<RadarSetTargetMessage>)RadarSetTargetMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
