package com.atsuishio.superbwarfare.item.misc;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.message.receive.ResetCameraTypeMessage;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import java.util.List;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MonitorItem extends Item {
   @NotNull
   public static final MonitorItem.Companion Companion = new MonitorItem.Companion(null);
   @NotNull
   public static final String LINKED = "Linked";
   @NotNull
   public static final String LINKED_DRONE = "LinkedDrone";
   @NotNull
   public static final String USING = "Using";

   public MonitorItem() {
      super(new Properties().stacksTo(1));
   }

   private final void resetDroneData(DroneEntity drone) {
      if (drone != null) {
         drone.getPersistentData().putBoolean("left", false);
         drone.getPersistentData().putBoolean("right", false);
         drone.getPersistentData().putBoolean("forward", false);
         drone.getPersistentData().putBoolean("backward", false);
         drone.getPersistentData().putBoolean("up", false);
         drone.getPersistentData().putBoolean("down", false);
      }
   }

   @NotNull
   public InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      ItemStack stack = player.getMainHandItem();
      if (stack.getTag() != null) {
         CompoundTag var10000 = stack.getTag();
         Intrinsics.checkNotNull(var10000);
         if (var10000.getBoolean("Linked")) {
            if (stack.getOrCreateTag().getBoolean("Using")) {
               stack.getOrCreateTag().putBoolean("Using", false);
               if (level.isClientSide && ClientEventHandler.lastCameraType != null) {
                  Options var7 = MinecraftUtil.getMc().options;
                  CameraType var10001 = ClientEventHandler.lastCameraType;
                  Intrinsics.checkNotNull(ClientEventHandler.lastCameraType);
                  var7.setCameraType(var10001);
               }
            } else {
               stack.getOrCreateTag().putBoolean("Using", true);
               if (level.isClientSide) {
                  ClientEventHandler.lastCameraType = MinecraftUtil.getMc().options.getCameraType();
                  MinecraftUtil.getMc().options.setCameraType(CameraType.THIRD_PERSON_BACK);
               }
            }

            Level var8 = player.level();
            Intrinsics.checkNotNullExpressionValue(var8, "level(...)");
            String var10 = stack.getOrCreateTag().getString("LinkedDrone");
            Intrinsics.checkNotNullExpressionValue(var10, "getString(...)");
            DroneEntity drone = EntityFindUtil.findDrone(var8, var10);
            this.resetDroneData(drone);
            InteractionResultHolder var9 = super.use(level, player, hand);
            Intrinsics.checkNotNullExpressionValue(var9, "use(...)");
            return var9;
         }
      }

      InteractionResultHolder var6 = super.use(level, player, hand);
      Intrinsics.checkNotNullExpressionValue(var6, "use(...)");
      return var6;
   }

   @NotNull
   public Multimap<Attribute, AttributeModifier> getAttributeModifiers(@NotNull EquipmentSlot slot, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      Intrinsics.checkNotNullParameter(stack, "stack");
      if (slot == EquipmentSlot.MAINHAND) {
         Builder builder = ImmutableMultimap.builder();
         builder.putAll(super.getAttributeModifiers(slot, stack));
         builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_UUID, "Item modifier", 2.0, Operation.ADDITION));
         builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_UUID, "Item modifier", -2.4, Operation.ADDITION));
         ImmutableMultimap var4 = builder.build();
         Intrinsics.checkNotNullExpressionValue(var4, "build(...)");
         return (Multimap<Attribute, AttributeModifier>)var4;
      } else {
         Multimap var10000 = super.getAttributeModifiers(slot, stack);
         Intrinsics.checkNotNullExpressionValue(var10000, "getAttributeModifiers(...)");
         return var10000;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(@NotNull ItemStack stack, @Nullable Level world, @NotNull List<Component> list, @NotNull TooltipFlag flag) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(list, "list");
      Intrinsics.checkNotNullParameter(flag, "flag");
      if (stack.getOrCreateTag().contains("LinkedDrone") && !Intrinsics.areEqual(stack.getOrCreateTag().getString("LinkedDrone"), "none")) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            if (stack.getOrCreateTag().contains("PosX") && stack.getOrCreateTag().contains("PosY") && stack.getOrCreateTag().contains("PosZ")) {
               Vec3 droneVec = new Vec3(
                  stack.getOrCreateTag().getDouble("PosX"), stack.getOrCreateTag().getDouble("PosY"), stack.getOrCreateTag().getDouble("PosZ")
               );
               Object[] var7 = new Object[]{FormatTool.format1D(player.position().distanceTo(droneVec), "m")};
               MutableComponent var10001 = Component.translatable("des.superbwarfare.monitor", var7).withStyle(ChatFormatting.GRAY);
               Intrinsics.checkNotNullExpressionValue(var10001, "withStyle(...)");
               list.add(var10001);
               var10001 = Component.literal(
                  "X: "
                     + FormatTool.format1D$default(droneVec.x, null, 2, null)
                     + " Y: "
                     + FormatTool.format1D$default(droneVec.y, null, 2, null)
                     + " Z: "
                     + FormatTool.format1D$default(droneVec.z, null, 2, null)
               );
               Intrinsics.checkNotNullExpressionValue(var10001, "literal(...)");
               list.add(var10001);
            }
         }
      }
   }

   public boolean shouldCauseReequipAnimation(@Nullable ItemStack oldStack, @Nullable ItemStack newStack, boolean slotChanged) {
      return false;
   }

   public void inventoryTick(@NotNull ItemStack itemstack, @NotNull Level world, @NotNull Entity entity, int slot, boolean selected) {
      Intrinsics.checkNotNullParameter(itemstack, "itemstack");
      Intrinsics.checkNotNullParameter(world, "world");
      Intrinsics.checkNotNullParameter(entity, "entity");
      super.inventoryTick(itemstack, world, entity, slot, selected);
      Level var10000 = entity.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      String var10001 = itemstack.getOrCreateTag().getString("LinkedDrone");
      Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
      DroneEntity drone = EntityFindUtil.findDrone(var10000, var10001);
      if (!selected) {
         if (itemstack.getOrCreateTag().getBoolean("Using")) {
            itemstack.getOrCreateTag().putBoolean("Using", false);
            if (entity.level().isClientSide && ClientEventHandler.lastCameraType != null) {
               Options var7 = MinecraftUtil.getMc().options;
               CameraType var9 = ClientEventHandler.lastCameraType;
               Intrinsics.checkNotNull(ClientEventHandler.lastCameraType);
               var7.setCameraType(var9);
            }
         }

         this.resetDroneData(drone);
      } else if (drone == null && itemstack.getOrCreateTag().getBoolean("Using")) {
         itemstack.getOrCreateTag().putBoolean("Using", false);
         if (entity.level().isClientSide && ClientEventHandler.lastCameraType != null) {
            Options var8 = MinecraftUtil.getMc().options;
            CameraType var10 = ClientEventHandler.lastCameraType;
            Intrinsics.checkNotNull(ClientEventHandler.lastCameraType);
            var8.setCameraType(var10);
         }
      }
   }

   @JvmStatic
   public static final void link(@NotNull ItemStack itemstack, @NotNull String id) {
      Companion.link(itemstack, id);
   }

   @JvmStatic
   public static final void disLink(@NotNull ItemStack itemstack, @Nullable Player player) {
      Companion.disLink(itemstack, player);
   }

   @JvmStatic
   public static final void getDronePos(@NotNull ItemStack itemstack, @NotNull Vec3 vec3) {
      Companion.getDronePos(itemstack, vec3);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void link(@NotNull ItemStack itemstack, @NotNull String id) {
         Intrinsics.checkNotNullParameter(itemstack, "itemstack");
         Intrinsics.checkNotNullParameter(id, "id");
         itemstack.getOrCreateTag().putBoolean("Linked", true);
         itemstack.getOrCreateTag().putString("LinkedDrone", id);
      }

      @JvmStatic
      public final void disLink(@NotNull ItemStack itemstack, @Nullable Player player) {
         Intrinsics.checkNotNullParameter(itemstack, "itemstack");
         itemstack.getOrCreateTag().putBoolean("Linked", false);
         itemstack.getOrCreateTag().putString("LinkedDrone", "none");
         if (player instanceof ServerPlayer) {
            MinecraftUtil.sendPacket(player, ResetCameraTypeMessage.INSTANCE);
         }
      }

      @JvmStatic
      public final void getDronePos(@NotNull ItemStack itemstack, @NotNull Vec3 vec3) {
         Intrinsics.checkNotNullParameter(itemstack, "itemstack");
         Intrinsics.checkNotNullParameter(vec3, "vec3");
         itemstack.getOrCreateTag().putDouble("PosX", vec3.x);
         itemstack.getOrCreateTag().putDouble("PosY", vec3.y);
         itemstack.getOrCreateTag().putDouble("PosZ", vec3.z);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
