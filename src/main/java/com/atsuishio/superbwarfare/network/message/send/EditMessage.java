package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleBeltSelection;
import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionPolicy;
import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionResult;
import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.tools.SoundToolKt;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class EditMessage extends ServerPacketPayload {
   @NotNull
   public static final EditMessage.Companion Companion = new EditMessage.Companion(null);
   private final int type;
   private final boolean add;
   private final boolean isVehicle;

   public EditMessage(int type, boolean add, boolean isVehicle) {
      this.type = type;
      this.add = add;
      this.isVehicle = isVehicle;
   }

   public final int getType() {
      return this.type;
   }

   public final boolean getAdd() {
      return this.add;
   }

   public final boolean isVehicle() {
      return this.isVehicle;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      Entity vehicle = player.getVehicle();
      if (this.isVehicle && vehicle instanceof VehicleEntity) {
         if (this.type != 5) {
            return;
         }

         ((VehicleEntity)vehicle).modifyGunData(((VehicleEntity)vehicle).getSeatIndex((Entity)player), EditMessage::handler$lambda$0);
      } else {
         ItemStack stack = player.getMainHandItem();
         Item item = stack.getItem();
         if (!(item instanceof GunItem)) {
            return;
         }

         GunData.Companion var10000 = GunData.Companion;
         Intrinsics.checkNotNull(stack);
         GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
         switch (this.type) {
            case 0: {
               int att = data.attachment.get(AttachmentType.BARREL);
               att = this.setAttachment(((GunItem)item).getValidBarrels(), att, this.add);
               data.attachment.set(AttachmentType.BARREL, att);
               break;
            }
            case 1: {
               int att = data.attachment.get(AttachmentType.SCOPE);
               att = this.setAttachment(((GunItem)item).getValidScopes(), att, this.add);
               data.attachment.set(AttachmentType.SCOPE, att);
               break;
            }
            case 2: {
               int att = data.attachment.get(AttachmentType.GRIP);
               att = this.setAttachment(((GunItem)item).getValidGrips(), att, this.add);
               data.attachment.set(AttachmentType.GRIP, att);
               break;
            }
            case 3: {
               int att = data.attachment.get(AttachmentType.STOCK);
               att = this.setAttachment(((GunItem)item).getValidStocks(), att, this.add);
               data.attachment.set(AttachmentType.STOCK, att);
               break;
            }
            case 4: {
               int att = data.attachment.get(AttachmentType.MAGAZINE);
               att = this.setAttachment(((GunItem)item).getValidMagazines(), att, this.add);
               data.withdrawAmmo((Entity)player);
               data.attachment.set(AttachmentType.MAGAZINE, att);
               break;
            }
            case 5:
               if (!cycleAmmoConsumer$default(this, data, this.add, (Entity)player, null, 4, null)) {
                  data.save();
                  return;
               }
         }

         data.save();
         Player var17 = (Player)player;
         Object var10001 = ModSounds.EDIT.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         SoundToolKt.playLocalSound(var17, (SoundEvent)var10001, 1.0F, 1.0F);
      }
   }

   private final boolean cycleAmmoConsumer(GunData $this$cycleAmmoConsumer, boolean add, Entity ammoSupplier, ReloadTransitionPolicy policy) {
      int size = $this$cycleAmmoConsumer.get(GunProp.AMMO_CONSUMER).size();
      if (size == 0) {
         return false;
      } else {
         int currentIndex = Math.floorMod($this$cycleAmmoConsumer.selectedAmmoType.get(), size);
         int targetIndex = Math.floorMod(currentIndex + (add ? 1 : -1), size);
         ReloadTransitionResult transition = $this$cycleAmmoConsumer.changeAmmoConsumerWithResult(targetIndex, ammoSupplier, policy);
         return !Intrinsics.areEqual(transition.getPreviousAmmoConsumerIndex(), transition.getSelectedAmmoConsumerIndex());
      }
   }

   // $VF: synthetic method
   static boolean cycleAmmoConsumer$default(EditMessage var0, GunData var1, boolean var2, Entity var3, ReloadTransitionPolicy var4, int var5, Object var6) {
      if ((var5 & 4) != 0) {
         var4 = ReloadTransitionPolicy.LEGACY;
      }

      return var0.cycleAmmoConsumer(var1, var2, var3, var4);
   }

   private final int setAttachment(int[] arr, int value, boolean add) {
      if (arr.length == 0) {
         return 0;
      } else {
         int[] var10000 = Arrays.copyOf(arr, arr.length);
         Intrinsics.checkNotNullExpressionValue(var10000, "copyOf(...)");
         List sorted = ArraysKt.sorted(var10000);
         int index = CollectionsKt.binarySearch$default(sorted, value, 0, 0, 6, null);
         if (index < 0) {
            index = -index - 1;
         }

         index = (add ? index + 1 : index + arr.length - 1) % arr.length;
         return ((Number)sorted.get(index)).intValue();
      }
   }

   public final int component1() {
      return this.type;
   }

   public final boolean component2() {
      return this.add;
   }

   public final boolean component3() {
      return this.isVehicle;
   }

   @NotNull
   public final EditMessage copy(int type, boolean add, boolean isVehicle) {
      return new EditMessage(type, add, isVehicle);
   }

   // $VF: synthetic method
   public static EditMessage copy$default(EditMessage var0, int var1, boolean var2, boolean var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.type;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.add;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.isVehicle;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "EditMessage(type=" + this.type + ", add=" + this.add + ", isVehicle=" + this.isVehicle + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.type);
      result = result * 31 + Boolean.hashCode(this.add);
      return result * 31 + Boolean.hashCode(this.isVehicle);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EditMessage var2)) {
         return false;
      } else if (this.type != var2.type) {
         return false;
      } else {
         return this.add != var2.add ? false : this.isVehicle == var2.isVehicle;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(EditMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.type);
      output.encodeBooleanElement(serialDesc, 1, self.add);
      output.encodeBooleanElement(serialDesc, 2, self.isVehicle);
   }

   // $VF: synthetic method
   public EditMessage(int seen0, int type, boolean add, boolean isVehicle, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, EditMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.type = type;
      this.add = add;
      this.isVehicle = isVehicle;
   }

   private static final void handler$lambda$0(Entity $vehicle, EditMessage this$0, ServerPlayer $player, GunData data) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(data, "data");
      boolean changed = VehicleBeltSelection.swap((VehicleEntity)$vehicle, data)
         || this$0.cycleAmmoConsumer(data, this$0.add, ((VehicleEntity)$vehicle).getAmmoSupplier(), ((VehicleEntity)$vehicle).vehicleReloadTransitionPolicy());
      if (changed) {
         VehicleReloadAudio.cancel((VehicleEntity)$vehicle, data.vehicleWeaponIdentity, "ammo_consumer_changed");
         SoundEvent var10000 = data.get(GunProp.SOUND_INFO).getChange();
         if (var10000 != null) {
            SoundEvent sound = var10000;
            SoundToolKt.playLocalSound((Player)$player, sound, 4.0F, 1.0F);
         }
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<EditMessage> {
      @NotNull
      public static final EditMessage.$serializer INSTANCE = new EditMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull EditMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         EditMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final EditMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         boolean var7 = false;
         boolean var8 = false;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         if (var9.decodeSequentially()) {
            var6 = var9.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var9.decodeBooleanElement(var2, 1);
            var5 |= 2;
            var8 = var9.decodeBooleanElement(var2, 2);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var9.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var9.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var9.decodeBooleanElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var9.decodeBooleanElement(var2, 2);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var9.endStructure(var2);
         return new EditMessage(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, BooleanSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (EditMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor("com.atsuishio.superbwarfare.network.message.send.EditMessage", INSTANCE, 3);
         var0.addElement("type", false);
         var0.addElement("add", false);
         var0.addElement("isVehicle", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<EditMessage> serializer() {
         return (KSerializer<EditMessage>)EditMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
