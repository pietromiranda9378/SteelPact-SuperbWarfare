package com.atsuishio.superbwarfare.client;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import org.jetbrains.annotations.NotNull;

public final class DetachedRoundsClient {
   @NotNull
   public static final DetachedRoundsClient INSTANCE = new DetachedRoundsClient();

   private DetachedRoundsClient() {
   }

   @JvmStatic
   public static final void accept(@NotNull byte[] records) {
      Intrinsics.checkNotNullParameter(records, "records");
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         ClientLevel level = var10000;
         FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(records));

         while (buf.isReadable()) {
            var10000 = (ClientLevel)BuiltInRegistries.ENTITY_TYPE.byId(buf.readVarInt());
            Intrinsics.checkNotNullExpressionValue(var10000, "byId(...)");
            EntityType type = (EntityType)var10000;
            int id = buf.readVarInt();
            UUID uuid = buf.readUUID();
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            byte pitch = buf.readByte();
            byte yaw = buf.readByte();
            byte headYaw = buf.readByte();
            short vx = buf.readShort();
            short vy = buf.readShort();
            short vz = buf.readShort();
            ByteBuf spawn = buf.readBytes(buf.readVarInt());
            ArrayList data = new ArrayList();

            while (true) {
               int index = buf.readUnsignedByte();
               if (index == 255) {
                  Entity entity = type.create((Level)level);
                  if (entity == null) {
                     spawn.release();
                  } else {
                     entity.syncPacketPositionCodec(x, y, z);
                     entity.absMoveTo(x, y, z, yaw * 360 / 256.0F, pitch * 360 / 256.0F);
                     entity.setYHeadRot(headYaw * 360 / 256.0F);
                     entity.setYBodyRot(headYaw * 360 / 256.0F);
                     entity.setId(id);
                     entity.setUUID(uuid);
                     level.putNonPlayerEntity(id, entity);
                     entity.lerpMotion(vx / 8000.0, vy / 8000.0, vz / 8000.0);
                     FriendlyByteBuf spawnData = new FriendlyByteBuf(spawn);

                     try {
                        IEntityAdditionalSpawnData var27 = entity instanceof IEntityAdditionalSpawnData ? (IEntityAdditionalSpawnData)entity : null;
                        if ((entity instanceof IEntityAdditionalSpawnData ? (IEntityAdditionalSpawnData)entity : null) != null) {
                           var27.readSpawnData(spawnData);
                        }
                     } finally {
                        spawnData.release();
                     }

                     if (!data.isEmpty()) {
                        entity.getEntityData().assignValues(data);
                     }
                  }
                  break;
               }

               data.add(DataValue.read(buf, index));
            }
         }
      }
   }
}
