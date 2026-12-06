package com.atsuishio.superbwarfare.capability;

import com.atsuishio.superbwarfare.capability.living.PhosphorusFireCapability;
import com.atsuishio.superbwarfare.capability.player.PlayerVariable;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.network.message.receive.PlayerVariablesSyncMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber
public final class CapabilityHandler {
   @NotNull
   public static final CapabilityHandler INSTANCE = new CapabilityHandler();

   private CapabilityHandler() {
   }

   @SubscribeEvent
   public static void __sub_registerCapabilities_1(@NotNull AttachCapabilitiesEvent<Entity> event) {
      INSTANCE.registerCapabilities(event);
   }

   public final void registerCapabilities(@NotNull AttachCapabilitiesEvent<Entity> event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity entity = (Entity)event.getObject();
      if (entity instanceof LivingEntity) {
         ResourceLocation var10001 = PhosphorusFireCapability.Companion.getID();
         LazyOptional var10003 = LazyOptional.of(CapabilityHandler::registerCapabilities$lambda$0);
         Intrinsics.checkNotNullExpressionValue(var10003, "of(...)");
         event.addCapability(var10001, (ICapabilityProvider)this.createProvider(var10003, ModCapabilities.PHOSPHORUS_FIRE_CAPABILITY));
      }

      if (entity instanceof Player) {
         if (!(entity instanceof FakePlayer)) {
            ResourceLocation var3 = PlayerVariable.Companion.getID();
            LazyOptional var4 = LazyOptional.of(CapabilityHandler::registerCapabilities$lambda$1);
            Intrinsics.checkNotNullExpressionValue(var4, "of(...)");
            event.addCapability(var3, (ICapabilityProvider)this.createProvider(var4, ModCapabilities.PLAYER_VARIABLE));
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onPlayerLoggedIn_2(@NotNull PlayerLoggedInEvent event) {
      INSTANCE.onPlayerLoggedIn(event);
   }

   public final void onPlayerLoggedIn(@NotNull PlayerLoggedInEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player player = event.getEntity();
      if (player instanceof ServerPlayer) {
         MinecraftUtil.sendPacket(
            player, new PlayerVariablesSyncMessage(((ServerPlayer)player).getId(), PlayerVariable.Companion.getOrDefault((Entity)player).compareAndUpdate())
         );
      }
   }

   @SubscribeEvent
   public static void __sub_onPlayerRespawn_3(@NotNull PlayerRespawnEvent event) {
      INSTANCE.onPlayerRespawn(event);
   }

   public final void onPlayerRespawn(@NotNull PlayerRespawnEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player player = event.getEntity();
      if (player instanceof ServerPlayer) {
         MinecraftUtil.sendPacket(
            player, new PlayerVariablesSyncMessage(((ServerPlayer)player).getId(), PlayerVariable.Companion.getOrDefault((Entity)player).compareAndUpdate())
         );
      }
   }

   @SubscribeEvent
   public static void __sub_onPlayerChangeDimension_4(@NotNull PlayerChangedDimensionEvent event) {
      INSTANCE.onPlayerChangeDimension(event);
   }

   public final void onPlayerChangeDimension(@NotNull PlayerChangedDimensionEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player player = event.getEntity();
      if (player instanceof ServerPlayer) {
         MinecraftUtil.sendPacket(
            player, new PlayerVariablesSyncMessage(((ServerPlayer)player).getId(), PlayerVariable.Companion.getOrDefault((Entity)player).forceUpdate())
         );
      }
   }

   @SubscribeEvent
   public static void __sub_clonePlayer_5(@NotNull Clone event) {
      INSTANCE.clonePlayer(event);
   }

   public final void clonePlayer(@NotNull Clone event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.getOriginal().revive();
      if (!event.getEntity().level().isClientSide()) {
         PlayerVariable.Companion var10000 = PlayerVariable.Companion;
         Player var10001 = event.getOriginal();
         Intrinsics.checkNotNullExpressionValue(var10001, "getOriginal(...)");
         PlayerVariable original = var10000.getOrDefault((Entity)var10001);
         PlayerVariable clone = (PlayerVariable)event.getEntity().getCapability(ModCapabilities.PLAYER_VARIABLE, null).orElse(new PlayerVariable());

         for (Ammo type : CapabilityHandler.EntriesMappings.entries$0) {
            type.set(clone, type.get(original));
         }

         clone.setActiveThermalImaging(original.getActiveThermalImaging());
         Player player = event.getEntity();
         if (!player.level().isClientSide()) {
            PlayerVariable var7 = (PlayerVariable)player.getCapability(ModCapabilities.PLAYER_VARIABLE, null).orElse(new PlayerVariable());
            Intrinsics.checkNotNull(player);
            var7.sync((Entity)player);
         }
      }
   }

   @NotNull
   public final <T extends INBTSerializable<CompoundTag>> ICapabilitySerializable<CompoundTag> createProvider(
      @NotNull final LazyOptional<T> instance, @NotNull final Capability<T> capability
   ) {
      Intrinsics.checkNotNullParameter(instance, "instance");
      Intrinsics.checkNotNullParameter(capability, "capability");
      return new ICapabilitySerializable<CompoundTag>() {
         public <C> LazyOptional<C> getCapability(Capability<C> cap, Direction side) {
            Intrinsics.checkNotNullParameter(cap, "cap");
            LazyOptional var10000 = capability.orEmpty(cap, instance.cast());
            Intrinsics.checkNotNullExpressionValue(var10000, "orEmpty(...)");
            return var10000;
         }

         public CompoundTag serializeNBT() {
            Tag var10000 = ((INBTSerializable)instance.orElseThrow(() -> serializeNBT$lambda$0())).serializeNBT();
            Intrinsics.checkNotNullExpressionValue(var10000, "serializeNBT(...)");
            return (CompoundTag)var10000;
         }

         public void deserializeNBT(CompoundTag nbt) {
            Intrinsics.checkNotNullParameter(nbt, "nbt");
            ((INBTSerializable)instance.orElseThrow(() -> deserializeNBT$lambda$1())).deserializeNBT((Tag)nbt);
         }

         private static final NullPointerException serializeNBT$lambda$0() {
            return new NullPointerException();
         }

         private static final NullPointerException deserializeNBT$lambda$1() {
            return new NullPointerException();
         }

      };
   }

   private static final PhosphorusFireCapability registerCapabilities$lambda$0() {
      return new PhosphorusFireCapability();
   }

   private static final PlayerVariable registerCapabilities$lambda$1() {
      return new PlayerVariable();
   }

   // $VF: synthetic class
      public class EntriesMappings {
      // $VF: synthetic field
      public static final EnumEntries<Ammo> entries$0 = EnumEntriesKt.enumEntries(Ammo.values());
   }
}
