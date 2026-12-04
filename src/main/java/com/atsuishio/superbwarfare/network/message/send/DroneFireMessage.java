package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.Vector3fSerializer;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SoundToolKt;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent.Context;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@Serializable
public final class DroneFireMessage extends ServerPacketPayload {
   @NotNull
   public static final DroneFireMessage.Companion Companion = new DroneFireMessage.Companion(null);
   @NotNull
   private final Vector3f pos;

   public DroneFireMessage(@NotNull Vector3f pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      super();
      this.pos = pos;
   }

   @NotNull
   public final Vector3f getPos() {
      return this.pos;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = player.getMainHandItem();
      CompoundTag mainTag = stack.getOrCreateTag();
      if (stack.is((Item)ModItems.MONITOR.get()) && mainTag.getBoolean("Using") && mainTag.getBoolean("Linked")) {
         Level var10000 = player.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         String var10001 = mainTag.getString("LinkedDrone");
         Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
         DroneEntity var12 = EntityFindUtil.findDrone(var10000, var10001);
         if (var12 == null) {
            return;
         }

         DroneEntity drone = var12;
         ItemStack var13 = player.getOffhandItem();
         Intrinsics.checkNotNullExpressionValue(var13, "getOffhandItem(...)");
         RegistryObject[] offStack = new RegistryObject[]{ModItems.FIRING_PARAMETERS, ModItems.ARTILLERY_INDICATOR};
         if (MinecraftUtil.is(var13, offStack)) {
            ItemStack offStackx = player.getOffhandItem();
            Intrinsics.checkNotNull(offStackx);
            FiringParametersItem.Parameters var7 = FiringParametersItemKt.getFiringParameters(offStackx);
            int radius = var7.component2();
            boolean isDepressed = var7.component3();
            FiringParametersItemKt.setFiringParameters(
               offStackx, new FiringParametersItem.Parameters(new BlockPos((int)this.pos.x, (int)this.pos.y, (int)this.pos.z), radius, isDepressed)
            );
            player.displayClientMessage(
               (Component)Component.translatable("tips.superbwarfare.mortar.target_pos")
                  .withStyle(ChatFormatting.GRAY)
                  .append((Component)Component.literal("[" + this.pos.x() + ", " + this.pos.y() + ", " + this.pos.z() + "]")),
               true
            );
            Player var14 = (Player)player;
            var10001 = (String)ModSounds.CANNON_ZOOM_IN.get();
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            SoundToolKt.playLocalSound(var14, (SoundEvent)var10001, 2.0F, 1.0F);
            Item item = offStackx.getItem();
            if (item instanceof ArtilleryIndicatorItem) {
               ((ArtilleryIndicatorItem)item).setTarget(offStackx, (Player)player);
            }
         } else {
            drone.fire = true;
         }
      }
   }

   @NotNull
   public final Vector3f component1() {
      return this.pos;
   }

   @NotNull
   public final DroneFireMessage copy(@NotNull Vector3f pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      return new DroneFireMessage(pos);
   }

   // $VF: synthetic method
   public static DroneFireMessage copy$default(DroneFireMessage var0, Vector3f var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.pos;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "DroneFireMessage(pos=" + this.pos + ")";
   }

   @Override
   public int hashCode() {
      return this.pos.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof DroneFireMessage var2) ? false : Intrinsics.areEqual(this.pos, var2.pos);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(DroneFireMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)Vector3fSerializer.INSTANCE, self.pos);
   }

   // $VF: synthetic method
   public DroneFireMessage(int seen0, Vector3f pos, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, DroneFireMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.pos = pos;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<DroneFireMessage> {
      @NotNull
      public static final DroneFireMessage.$serializer INSTANCE = new DroneFireMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull DroneFireMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         DroneFireMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final DroneFireMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         Vector3f var6 = null;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = (Vector3f)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var6);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (Vector3f)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new DroneFireMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{Vector3fSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (DroneFireMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.DroneFireMessage", INSTANCE, 1
         );
         var0.addElement("pos", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<DroneFireMessage> serializer() {
         return (KSerializer<DroneFireMessage>)DroneFireMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
