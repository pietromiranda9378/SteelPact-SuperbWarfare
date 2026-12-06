package com.atsuishio.superbwarfare.item.curio;

import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage;
import com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.SequencesKt;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public class IffItem extends Item implements ICurioItem {
   @NotNull
   public static final IffItem.Companion Companion = new IffItem.Companion(null);

   public IffItem() {
      super(new Properties().stacksTo(1));
   }

   public boolean canEquip(@NotNull SlotContext slotContext, @Nullable ItemStack stack) {
      Intrinsics.checkNotNullParameter(slotContext, "slotContext");
      Object var3 = CuriosApi.getCuriosInventory(slotContext.entity()).map(_a0 -> IffItem.canEquip$lambda$0(this, (ICuriosItemHandler)_a0)).orElse(false);
      Intrinsics.checkNotNullExpressionValue(var3, "orElse(...)");
      return (Boolean)var3;
   }

   public void appendHoverText(@NotNull ItemStack pStack, @Nullable Level pLevel, @NotNull List<Component> pTooltipComponents, @NotNull TooltipFlag pIsAdvanced) {
      Intrinsics.checkNotNullParameter(pStack, "pStack");
      Intrinsics.checkNotNullParameter(pTooltipComponents, "pTooltipComponents");
      Intrinsics.checkNotNullParameter(pIsAdvanced, "pIsAdvanced");
      pTooltipComponents.add(Component.translatable("des.superbwarfare.iff_1").withStyle(ChatFormatting.GRAY));
   }

   private static final Boolean canEquip$lambda$0(IffItem this$0, ICuriosItemHandler it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      return it.findFirstCurio(this$0).isEmpty();
   }

   private static final Boolean canEquip$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Boolean)$tmp0.invoke(p0);
   }

   @EventBusSubscriber
         public static final class Companion {
      private Companion() {
      }

      @SubscribeEvent
      public static void __sub_onIFFItemServerTick_1(@NotNull ServerTickEvent event) {
         Companion.onIFFItemServerTick(event);
      }

      public final void onIFFItemServerTick(@NotNull ServerTickEvent event) {
         Intrinsics.checkNotNullParameter(event, "event");
         if (event.phase != Phase.START) {
            if ((Boolean)MiscConfig.SYNC_ENTITY_OVER_RANGE.get()) {
               MinecraftServer server = event.getServer();
               int var10000 = server.getTickCount();
               Object var10001 = MiscConfig.SYNC_ENTITY_INTERVAL.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               if (var10000 % ((Number)var10001).intValue() == 0) {
                  for (ServerLevel level : server.getAllLevels()) {
                     long scanStarted = NetworkTelemetry.INSTANCE.isEnabled() ? System.nanoTime() : 0L;
                     Iterable var11 = level.getAllEntities();
                     Intrinsics.checkNotNullExpressionValue(var11, "getAllEntities(...)");
                     List entities = SequencesKt.toList(SequencesKt.filter(CollectionsKt.asSequence(var11), _a0 -> IffItem.Companion.onIFFItemServerTick$lambda$0((Entity)_a0)));
                     List players = server.getPlayerList().getPlayers();

                     for (ServerPlayer player : (java.lang.Iterable<ServerPlayer>)(players)) {
                        if (player.isAlive()) {
                           CuriosApi.getCuriosInventory((LivingEntity)player).ifPresent(_a0 -> IffItem.Companion.onIFFItemServerTick$lambda$5(entities, player, level, players, scanStarted, (ICuriosItemHandler)_a0));
                        }
                     }
                  }
               }
            }
         }
      }

      private static final boolean onIFFItemServerTick$lambda$0(Entity it) {
         return it instanceof VehicleEntity && SeekTool.NOT_IN_SMOKE.test(it);
      }

      private static final PlayerInfoSyncMessage.SyncedPlayerInfo onIFFItemServerTick$lambda$5$lambda$3$lambda$2(
         ServerLevel $level, ServerPlayer $player, ServerPlayer it
      ) {
         if (!Intrinsics.areEqual($level, it.level())) {
            return null;
         } else if (!SeekTool.IS_FRIENDLY.test($player, it)) {
            return null;
         } else {
            Entity vehicle = it.getVehicle();
            PlayerInfoSyncMessage.SyncedPlayerInfo var10000;
            if (vehicle != null) {
               UUID var10002 = it.getUUID();
               Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
               Vec3 var4 = vehicle instanceof VehicleEntity ? VectorTool.lerpGetEntityBoundingBoxCenter(vehicle, 1.0F) : it.position();
               Intrinsics.checkNotNull(var4);
               String var10004 = it.getDisplayName().getString();
               Intrinsics.checkNotNullExpressionValue(var10004, "getString(...)");
               var10000 = new PlayerInfoSyncMessage.SyncedPlayerInfo(var10002, var4, var10004, true, Intrinsics.areEqual(it, vehicle.getFirstPassenger()));
            } else {
               UUID var5 = it.getUUID();
               Intrinsics.checkNotNullExpressionValue(var5, "getUUID(...)");
               Vec3 var10003 = it.position();
               Intrinsics.checkNotNullExpressionValue(var10003, "position(...)");
               String var6 = it.getDisplayName().getString();
               Intrinsics.checkNotNullExpressionValue(var6, "getString(...)");
               var10000 = new PlayerInfoSyncMessage.SyncedPlayerInfo(var5, var10003, var6, false, false);
            }

            return var10000;
         }
      }

      private static final Unit onIFFItemServerTick$lambda$5$lambda$3(
         List $entities, ServerPlayer $player, ServerLevel $level, List $players, long $scanStarted, SlotResult it
      ) {
         Intrinsics.checkNotNullParameter($entities, "$entities");
         Intrinsics.checkNotNullParameter(it, "it");
         Iterable $this$mapNotNull$iv = $entities;
         int $i$f$mapNotNull = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
            Entity itx = (Entity)element$iv$iv$iv;
            int $i$a$_mapNotNull_IffItem$Companion$onIFFItemServerTick$1$1$list$1 = 0;
            EntitySyncMessage.SyncedEntity var10000;
            if (!SeekTool.IS_FRIENDLY.test($player, itx)) {
               var10000 = null;
            } else {
               int var10002 = itx.getId();
               ResourceLocation var10003 = ForgeRegistries.ENTITY_TYPES.getKey(itx.getType());
               Intrinsics.checkNotNull(var10003);
               Vec3 var10004 = itx.position();
               Intrinsics.checkNotNullExpressionValue(var10004, "position(...)");
               Vec3 var10005 = itx.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10005, "getDeltaMovement(...)");
               CompoundTag var10006 = itx.serializeNBT();
               Intrinsics.checkNotNullExpressionValue(var10006, "serializeNBT(...)");
               var10000 = new EntitySyncMessage.SyncedEntity(var10002, var10003, var10004, var10005, (Tag)var10006);
            }

            if (var10000 != null) {
               Object it$iv$iv = var10000;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         List list = CollectionsKt.toList((List)destination$iv$iv);
         Intrinsics.checkNotNull($player);
         Player var24 = (Player)$player;
         ResourceLocation var26 = $level.dimension().location();
         Intrinsics.checkNotNullExpressionValue(var26, "location(...)");
         MinecraftUtil.sendPacketTo(var24, new EntitySyncMessage(var26, list, true));
         Intrinsics.checkNotNull($players);
         List playerList = SequencesKt.toList(
            SequencesKt.mapNotNull(CollectionsKt.asSequence($players), _a0 -> IffItem.Companion.onIFFItemServerTick$lambda$5$lambda$3$lambda$2($level, $player, ((ServerPlayer)_a0)))
         );
         var24 = (Player)$player;
         var26 = $level.dimension().location();
         Intrinsics.checkNotNullExpressionValue(var26, "location(...)");
         MinecraftUtil.sendPacketTo(var24, new PlayerInfoSyncMessage(var26, playerList));
         NetworkTelemetry.recordSystemWork$default(
            NetworkTelemetry.INSTANCE,
            "contact.iff",
            $entities.size() + $players.size(),
            1,
            list.size(),
            0,
            $scanStarted == 0L ? 0L : System.nanoTime() - $scanStarted,
            16,
            null
         );
         return Unit.INSTANCE;
      }

      private static final void onIFFItemServerTick$lambda$5$lambda$4(Function1 $tmp0, Object p0) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         $tmp0.invoke(p0);
      }

      private static final Unit onIFFItemServerTick$lambda$5(
         List $entities, ServerPlayer $player, ServerLevel $level, List $players, long $scanStarted, ICuriosItemHandler c
      ) {
         Intrinsics.checkNotNullParameter($entities, "$entities");
         Intrinsics.checkNotNullParameter(c, "c");
         c.findFirstCurio((Item)ModItems.IFF.get()).ifPresent(_a0 -> IffItem.Companion.onIFFItemServerTick$lambda$5$lambda$3($entities, $player, $level, $players, $scanStarted, (SlotResult)_a0));
         return Unit.INSTANCE;
      }

      private static final void onIFFItemServerTick$lambda$6(Function1 $tmp0, Object p0) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         Intrinsics.checkNotNullParameter(p0, "p0");
         $tmp0.invoke(p0);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
