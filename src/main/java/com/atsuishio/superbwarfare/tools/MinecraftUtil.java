package com.atsuishio.superbwarfare.tools;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.RoundManager;
import com.atsuishio.superbwarfare.network.ClientPacketBudget;
import com.atsuishio.superbwarfare.network.NativeProjectileEvents;
import com.atsuishio.superbwarfare.network.NetworkRegistry;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import kotlin.Unit;
import kotlin.jvm.JvmName;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.PacketDistributor.PacketTarget;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@JvmName(name = "MinecraftUtil")
public final class MinecraftUtil {
   @OnlyIn(Dist.CLIENT)
   @NotNull
   public static final Minecraft getMc() {
      Minecraft var10000 = Minecraft.getInstance();
      Intrinsics.checkNotNullExpressionValue(var10000, "getInstance(...)");
      return var10000;
   }

   @OnlyIn(Dist.CLIENT)
   @Nullable
   public static final LocalPlayer getLocalPlayer() {
      return getMc().player;
   }

   @OnlyIn(Dist.CLIENT)
   @Nullable
   public static final ClientLevel getClientLevel() {
      return getMc().level;
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   public static final Font getFont() {
      Font var10000 = getMc().font;
      Intrinsics.checkNotNullExpressionValue(var10000, "font");
      return var10000;
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   public static final Options getOptions() {
      Options var10000 = getMc().options;
      Intrinsics.checkNotNullExpressionValue(var10000, "options");
      return var10000;
   }

   @OnlyIn(Dist.CLIENT)
   public static final boolean getNotInGame() {
      if (getMc().player == null) {
         return true;
      } else if (getMc().getOverlay() != null) {
         return true;
      } else if (getMc().screen != null) {
         return true;
      } else {
         return !getMc().mouseHandler.isMouseGrabbed() ? true : !getMc().isWindowActive();
      }
   }

   public static final int component1(@NotNull BlockPos $this$component1) {
      Intrinsics.checkNotNullParameter($this$component1, "this");
      return $this$component1.getX();
   }

   public static final int component2(@NotNull BlockPos $this$component2) {
      Intrinsics.checkNotNullParameter($this$component2, "this");
      return $this$component2.getY();
   }

   public static final int component3(@NotNull BlockPos $this$component3) {
      Intrinsics.checkNotNullParameter($this$component3, "this");
      return $this$component3.getZ();
   }

   @NotNull
   public static final MutableComponent plus(@NotNull MutableComponent $this$plus, @NotNull Component other) {
      Intrinsics.checkNotNullParameter($this$plus, "this");
      Intrinsics.checkNotNullParameter(other, "other");
      MutableComponent var10000 = $this$plus.append(other);
      Intrinsics.checkNotNullExpressionValue(var10000, "append(...)");
      return var10000;
   }

   @NotNull
   public static final MutableComponent plus(@NotNull MutableComponent $this$plus, @NotNull String other) {
      Intrinsics.checkNotNullParameter($this$plus, "this");
      Intrinsics.checkNotNullParameter(other, "other");
      MutableComponent var10000 = $this$plus.append((Component)Component.literal(other));
      Intrinsics.checkNotNullExpressionValue(var10000, "append(...)");
      return var10000;
   }

   public static final boolean isNullOrSpector(@Nullable Player $this$isNullOrSpector) {
      return $this$isNullOrSpector == null || $this$isNullOrSpector.isSpectator();
   }

   @NotNull
   public static final String toFormattedString(@Nullable Vec3 $this$toFormattedString) {
      return $this$toFormattedString == null
         ? "[ ---, ---, --- ]"
         : "[ "
            + FormatTool.format0D$default($this$toFormattedString.x, null, 2, null)
            + ", "
            + FormatTool.format0D$default($this$toFormattedString.y, null, 2, null)
            + ", "
            + FormatTool.format0D$default($this$toFormattedString.z, null, 2, null)
            + " ]";
   }

   public static final boolean isSameItemStack(@NotNull ItemStack a, @NotNull ItemStack b) {
      Intrinsics.checkNotNullParameter(a, "a");
      Intrinsics.checkNotNullParameter(b, "b");
      return sameWith(a, b);
   }

   public static final boolean sameWith(@NotNull ItemStack $this$sameWith, @Nullable ItemStack that) {
      Intrinsics.checkNotNullParameter($this$sameWith, "this");
      if (that == null) {
         return false;
      } else if (($this$sameWith.getTag() != null || !hasEmptyTag(that)) && (that.getTag() != null || !hasEmptyTag($this$sameWith))) {
         return ItemStack.isSameItemSameTags($this$sameWith, that);
      } else {
         ItemStack b = $this$sameWith.copy();
         int $i$a$_apply_MinecraftUtil$sameWith$a$1 = 0;
         b.setTag(null);
         ItemStack $this$sameWith_u24lambda_u240 = that.copy();
         int $i$a$_apply_MinecraftUtil$sameWith$b$1 = 0;
         $this$sameWith_u24lambda_u240.setTag(null);
         return ItemStack.isSameItemSameTags(b, $this$sameWith_u24lambda_u240);
      }
   }

   private static final boolean hasEmptyTag(ItemStack $this$hasEmptyTag) {
      CompoundTag var10000 = $this$hasEmptyTag.getTag();
      return var10000 != null ? var10000.isEmpty() : false;
   }

   public static final void sendPacket(@NotNull Player $this$sendPacket, @NotNull Object packet) {
      Intrinsics.checkNotNullParameter($this$sendPacket, "this");
      Intrinsics.checkNotNullParameter(packet, "packet");
      sendPacketTo($this$sendPacket, packet);
   }

   public static final void sendPacketTo(@NotNull Player player, @NotNull Object packet) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(packet, "packet");
      if (player instanceof ServerPlayer) {
         if (packet instanceof Packet) {
            ((ServerPlayer)player).connection.send((Packet)packet);
         } else {
            NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "dispatch.direct", 0, 1, 0, 0, 0L, 58, null);
            NetworkRegistry.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> MinecraftUtil.sendPacketTo$lambda$2(player)), packet);
         }
      }
   }

   public static final void sendPacketTo(@NotNull PacketTarget target, @NotNull Object packet) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(packet, "packet");
      NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "dispatch.target", 0, 0, 0, 0, 0L, 62, null);
      NetworkRegistry.PACKET_HANDLER.send(target, packet);
   }

   public static final void sendPacketToAll(@NotNull Object packet) {
      Intrinsics.checkNotNullParameter(packet, "packet");
      NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "dispatch.all", 0, 0, 0, 0, 0L, 62, null);
      NetworkRegistry.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), packet);
   }

   public static final void sendPacketToServer(@NotNull Object packet) {
      Intrinsics.checkNotNullParameter(packet, "packet");
      if (ClientPacketBudget.admit$default(ClientPacketBudget.INSTANCE, packet, 0L, 2, null)) {
         NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "dispatch.to_server", 0, 0, 0, 0, 0L, 62, null);
         NetworkRegistry.PACKET_HANDLER.sendToServer(packet);
      }
   }

   public static final void sendPacketToTrackingEntity(@NotNull Entity entity, @NotNull Object packet) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(packet, "packet");
      NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "dispatch.tracking", 0, 0, 0, 0, 0L, 62, null);
      if (!RoundManager.sendToTracking(entity, packet)) {
         if (!NativeProjectileEvents.INSTANCE.sendToTracking(entity, packet)) {
            NetworkRegistry.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY.with(() -> MinecraftUtil.sendPacketToTrackingEntity$lambda$3(entity)), packet);
         }
      }
   }

   public static final void sendPacketToTrackingThis(@NotNull Entity $this$sendPacketToTrackingThis, @NotNull Object packet) {
      Intrinsics.checkNotNullParameter($this$sendPacketToTrackingThis, "this");
      Intrinsics.checkNotNullParameter(packet, "packet");
      sendPacketToTrackingEntity($this$sendPacketToTrackingThis, packet);
   }

   public static final <T extends Event> boolean postEvent(@NotNull T event) {
      Intrinsics.checkNotNullParameter(event, "event");
      return MinecraftForge.EVENT_BUS.post(event);
   }

   public static final void queueClientWorkIfDelayed(int delay, @NotNull final Function0<Unit> block) {
      Intrinsics.checkNotNullParameter(block, "block");
      int $i$f$queueClientWorkIfDelayed = 0;
      if (delay > 0) {
         Mod.Companion.queueClientWork(delay, new Runnable() {
            @Override
            public final void run() {
               block.invoke();
            }
         });
      } else {
         block.invoke();
      }
   }

   public static final boolean is(@NotNull ItemStack $this$is, @NotNull RegistryObject<Item>... itemsRegistry) {
      Intrinsics.checkNotNullParameter($this$is, "this");
      Intrinsics.checkNotNullParameter(itemsRegistry, "itemsRegistry");
      Object[] $this$any$iv = itemsRegistry;
      int $i$f$any = 0;
      int var4 = 0;
      int var5 = itemsRegistry.length;

      boolean var10000;
      while (true) {
         if (var4 >= var5) {
            var10000 = false;
            break;
         }

         Object element$iv = $this$any$iv[var4];
         int $i$a$_any_MinecraftUtil$is$1 = 0;
         if ($this$is.is((Item)element$iv.get())) {
            var10000 = true;
            break;
         }

         var4++;
      }

      return var10000;
   }

   public static final boolean is(@NotNull ItemStack $this$is, @NotNull Item... items) {
      Intrinsics.checkNotNullParameter($this$is, "this");
      Intrinsics.checkNotNullParameter(items, "items");
      Object[] $this$any$iv = items;
      int $i$f$any = 0;
      int var4 = 0;
      int var5 = items.length;

      boolean var10000;
      while (true) {
         if (var4 >= var5) {
            var10000 = false;
            break;
         }

         Object element$iv = $this$any$iv[var4];
         int $i$a$_any_MinecraftUtil$is$2 = 0;
         if ($this$is.is((Item)element$iv)) {
            var10000 = true;
            break;
         }

         var4++;
      }

      return var10000;
   }

   private static final ServerPlayer sendPacketTo$lambda$2(Player $player) {
      Intrinsics.checkNotNullParameter($player, "$player");
      return (ServerPlayer)$player;
   }

   private static final Entity sendPacketToTrackingEntity$lambda$3(Entity $entity) {
      Intrinsics.checkNotNullParameter($entity, "$entity");
      return $entity;
   }
}
