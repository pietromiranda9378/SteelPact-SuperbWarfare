package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity;
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpRocketEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import java.util.Collection;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class ArtilleryIndicatorFireMessage extends ServerPacketPayload {
   @NotNull
   public static final ArtilleryIndicatorFireMessage INSTANCE = new ArtilleryIndicatorFireMessage();

   private ArtilleryIndicatorFireMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "this");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = player.getMainHandItem();
      if (player.getMainHandItem().is((Item)ModItems.MONITOR.get()) && player.getOffhandItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
         stack = player.getOffhandItem();
      }

      if (stack.is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
         CompoundTag mainTag = stack.getOrCreateTag();
         ListTag tags = mainTag.getList("Cannons", 10);
         if (tags.isEmpty()) {
            mainTag.remove("Type");
         } else {
            int i = 0;

            for (int var7 = ((Collection)tags).size(); i < var7; i++) {
               CompoundTag tag = tags.getCompound(i);
               Level var10000 = player.level();
               Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
               Entity entity = EntityFindUtil.findEntity(var10000, tag.getString("UUID"));
               if (!(entity instanceof VehicleEntity) || !((VehicleEntity)entity).isWreck()) {
                  if (entity instanceof ArtilleryEntity) {
                     GunData gunData = ((ArtilleryEntity)entity).getGunData("Main");
                     if (gunData != null && (entity instanceof MortarEntity || gunData.ammo.get() > 0)) {
                        Mod.Companion.queueServerWork(i % 5 + 1, () -> ArtilleryIndicatorFireMessage.handler$lambda$0(entity, player));
                     }
                  }

                  if (entity instanceof SodayoPickUpRocketEntity) {
                     ((SodayoPickUpRocketEntity)entity).vehicleShoot((LivingEntity)player, "Main");
                  }
               }
            }
         }
      }
   }

   private static final void handler$lambda$0(Entity $entity, ServerPlayer $player) {
      Intrinsics.checkNotNullParameter($player, "$player");
      ((ArtilleryEntity)$entity).vehicleShoot((LivingEntity)$player, "Main");
      ((ArtilleryEntity)$entity).resetTarget("Main");
   }
}
