package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage;
import com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ClientSyncedEntityHandler {
   @NotNull
   public static final ClientSyncedEntityHandler INSTANCE = new ClientSyncedEntityHandler();
   @JvmField
   @NotNull
   public static final ConcurrentHashMap<ClientSyncedEntityHandler.SyncedKey, ClientSyncedEntityHandler.ClientSyncedEntity> SYNCED_ENTITIES = new ConcurrentHashMap<>();
   @JvmField
   @NotNull
   public static final ConcurrentHashMap<ClientSyncedEntityHandler.SyncedPlayerKey, ClientSyncedEntityHandler.ClientSyncedPlayer> SYNCED_PLAYERS = new ConcurrentHashMap<>();

   private ClientSyncedEntityHandler() {
   }

   public final void sync(@NotNull ResourceLocation dim, @NotNull List<EntitySyncMessage.SyncedEntity> list, boolean friendly) {
      Intrinsics.checkNotNullParameter(dim, "dim");
      Intrinsics.checkNotNullParameter(list, "list");
      ClientLevel var10000 = MinecraftUtil.getMc().level;
      if (var10000 != null) {
         ClientLevel level = var10000;
         long time = System.currentTimeMillis();

         for (EntitySyncMessage.SyncedEntity syncedEntity : list) {
            ClientSyncedEntityHandler.SyncedKey key = new ClientSyncedEntityHandler.SyncedKey(dim, syncedEntity.getId(), friendly);
            ClientSyncedEntityHandler.ClientSyncedEntity existedEntity = SYNCED_ENTITIES.get(key);
            Entity entity = null;
            if (existedEntity != null) {
               entity = existedEntity.getEntity();
            } else {
               EntityType var17 = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(syncedEntity.getType());
               if (var17 == null) {
                  continue;
               }

               EntityType type = var17;
               Entity var18 = type.create((Level)level);
               if (var18 == null) {
                  continue;
               }

               entity = var18;
               Tag var14 = syncedEntity.getTag();
               CompoundTag var19 = var14 instanceof CompoundTag ? (CompoundTag)var14 : null;
               if ((var14 instanceof CompoundTag ? (CompoundTag)var14 : null) == null) {
                  continue;
               }

               CompoundTag tag = var19;
               entity.load(tag);
               entity.setId(syncedEntity.getId());
            }

            Vec3 pos = syncedEntity.getPos();
            entity.xo = pos.x;
            entity.yo = pos.y;
            entity.zo = pos.z;
            entity.setPos(syncedEntity.getPos());
            entity.setDeltaMovement(syncedEntity.getMotion());
            SYNCED_ENTITIES.put(key, new ClientSyncedEntityHandler.ClientSyncedEntity(entity, time));
         }
      }
   }

   public final void syncPlayerInfo(@NotNull ResourceLocation dim, @NotNull List<PlayerInfoSyncMessage.SyncedPlayerInfo> list) {
      Intrinsics.checkNotNullParameter(dim, "dim");
      Intrinsics.checkNotNullParameter(list, "list");
      if (MinecraftUtil.getMc().level != null) {
         long time = System.currentTimeMillis();

         for (PlayerInfoSyncMessage.SyncedPlayerInfo info : list) {
            ClientSyncedEntityHandler.SyncedPlayerKey key = new ClientSyncedEntityHandler.SyncedPlayerKey(dim, info.getUuid());
            SYNCED_PLAYERS.put(
               key, new ClientSyncedEntityHandler.ClientSyncedPlayer(time, info.getUuid(), info.getPos(), info.getName(), info.getOnVehicle(), info.isDriver())
            );
         }
      }
   }

   public final void clean() {
      long tick = System.currentTimeMillis();
      SYNCED_ENTITIES.values().removeIf(_a0 -> ClientSyncedEntityHandler.clean$lambda$0(tick, (ClientSyncedEntityHandler.ClientSyncedEntity)_a0));
      SYNCED_PLAYERS.values().removeIf(_a0 -> ClientSyncedEntityHandler.clean$lambda$2(tick, (ClientSyncedEntityHandler.ClientSyncedPlayer)_a0));
   }

   @JvmStatic
   @NotNull
   public static final List<Entity> getSyncedFriendlyEntities(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Map $this$filterKeys$iv = SYNCED_ENTITIES;
      int $i$f$filterKeys = 0;
      LinkedHashMap result$iv = new LinkedHashMap();

      for (Entry entry$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$filterKeys$iv.entrySet()) {
         ClientSyncedEntityHandler.SyncedKey it = (ClientSyncedEntityHandler.SyncedKey)entry$iv.getKey();
         int $i$a$_filterKeys_ClientSyncedEntityHandler$getSyncedFriendlyEntities$1 = 0;
         if (Intrinsics.areEqual(it.getDim(), level.dimension().location()) && it.getFriendly()) {
            result$iv.put(entry$iv.getKey(), entry$iv.getValue());
         }
      }

      $this$filterKeys$iv = result$iv;
      $i$f$filterKeys = 0;
      var destination$iv$iv = new ArrayList($this$filterKeys$iv.size());
      int $i$f$mapTo = 0;

      for (Entry item$iv$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$filterKeys$iv.entrySet()) {
         int $i$a$_map_ClientSyncedEntityHandler$getSyncedFriendlyEntities$2 = 0;
         destination$iv$iv.add(((ClientSyncedEntityHandler.ClientSyncedEntity)item$iv$iv.getValue()).getEntity());
      }

      return (List<Entity>)destination$iv$iv;
   }

   @JvmStatic
   @NotNull
   public static final List<Entity> getSyncedHostileEntities(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Map $this$filterKeys$iv = SYNCED_ENTITIES;
      int $i$f$filterKeys = 0;
      LinkedHashMap result$iv = new LinkedHashMap();

      for (Entry entry$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$filterKeys$iv.entrySet()) {
         ClientSyncedEntityHandler.SyncedKey it = (ClientSyncedEntityHandler.SyncedKey)entry$iv.getKey();
         int $i$a$_filterKeys_ClientSyncedEntityHandler$getSyncedHostileEntities$1 = 0;
         if (Intrinsics.areEqual(it.getDim(), level.dimension().location()) && !it.getFriendly()) {
            result$iv.put(entry$iv.getKey(), entry$iv.getValue());
         }
      }

      $this$filterKeys$iv = result$iv;
      $i$f$filterKeys = 0;
      var destination$iv$iv = new ArrayList($this$filterKeys$iv.size());
      int $i$f$mapTo = 0;

      for (Entry item$iv$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$filterKeys$iv.entrySet()) {
         int $i$a$_map_ClientSyncedEntityHandler$getSyncedHostileEntities$2 = 0;
         destination$iv$iv.add(((ClientSyncedEntityHandler.ClientSyncedEntity)item$iv$iv.getValue()).getEntity());
      }

      return (List<Entity>)destination$iv$iv;
   }

   @JvmStatic
   @NotNull
   public static final List<Entity> getSyncedEntities(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Map $this$filterKeys$iv = SYNCED_ENTITIES;
      int $i$f$filterKeys = 0;
      LinkedHashMap result$iv = new LinkedHashMap();

      for (Entry entry$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$filterKeys$iv.entrySet()) {
         ClientSyncedEntityHandler.SyncedKey it = (ClientSyncedEntityHandler.SyncedKey)entry$iv.getKey();
         int $i$a$_filterKeys_ClientSyncedEntityHandler$getSyncedEntities$1 = 0;
         if (Intrinsics.areEqual(it.getDim(), level.dimension().location())) {
            result$iv.put(entry$iv.getKey(), entry$iv.getValue());
         }
      }

      $this$filterKeys$iv = result$iv;
      $i$f$filterKeys = 0;
      var destination$iv$iv = new ArrayList($this$filterKeys$iv.size());
      int $i$f$mapTo = 0;

      for (Entry item$iv$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$filterKeys$iv.entrySet()) {
         int $i$a$_map_ClientSyncedEntityHandler$getSyncedEntities$2 = 0;
         destination$iv$iv.add(((ClientSyncedEntityHandler.ClientSyncedEntity)item$iv$iv.getValue()).getEntity());
      }

      return (List<Entity>)destination$iv$iv;
   }

   @JvmStatic
   @NotNull
   public static final List<ClientSyncedEntityHandler.ClientSyncedPlayer> getSyncedPlayerInfo(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Map $this$filterKeys$iv = SYNCED_PLAYERS;
      int $i$f$filterKeys = 0;
      LinkedHashMap result$iv = new LinkedHashMap();

      for (Entry entry$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$filterKeys$iv.entrySet()) {
         ClientSyncedEntityHandler.SyncedPlayerKey it = (ClientSyncedEntityHandler.SyncedPlayerKey)entry$iv.getKey();
         int $i$a$_filterKeys_ClientSyncedEntityHandler$getSyncedPlayerInfo$1 = 0;
         if (Intrinsics.areEqual(it.getDim(), level.dimension().location())) {
            result$iv.put(entry$iv.getKey(), entry$iv.getValue());
         }
      }

      $this$filterKeys$iv = result$iv;
      $i$f$filterKeys = 0;
      var destination$iv$iv = new ArrayList($this$filterKeys$iv.size());
      int $i$f$mapTo = 0;

      for (Entry item$iv$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$filterKeys$iv.entrySet()) {
         int $i$a$_map_ClientSyncedEntityHandler$getSyncedPlayerInfo$2 = 0;
         destination$iv$iv.add((ClientSyncedEntityHandler.ClientSyncedPlayer)item$iv$iv.getValue());
      }

      return (List<ClientSyncedEntityHandler.ClientSyncedPlayer>)destination$iv$iv;
   }

   private static final boolean clean$lambda$0(long $tick, ClientSyncedEntityHandler.ClientSyncedEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return $tick - it.getTimeStamp() > ((Number)MiscConfig.CLIENT_SYNC_EXPIRE_TIME.get()).intValue();
   }

   private static final boolean clean$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean clean$lambda$2(long $tick, ClientSyncedEntityHandler.ClientSyncedPlayer it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return $tick - it.getTimeStamp() > ((Number)MiscConfig.CLIENT_SYNC_EXPIRE_TIME.get()).intValue();
   }

   private static final boolean clean$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      public static final class ClientSyncedEntity {
      @NotNull
      private final Entity entity;
      private final long timeStamp;

      public ClientSyncedEntity(@NotNull Entity entity, long timeStamp) {
         super();
         Intrinsics.checkNotNullParameter(entity, "entity");
         this.entity = entity;
         this.timeStamp = timeStamp;
      }

      @NotNull
      public final Entity getEntity() {
         return this.entity;
      }

      public final long getTimeStamp() {
         return this.timeStamp;
      }

      @NotNull
      public final Entity component1() {
         return this.entity;
      }

      public final long component2() {
         return this.timeStamp;
      }

      @NotNull
      public final ClientSyncedEntityHandler.ClientSyncedEntity copy(@NotNull Entity entity, long timeStamp) {
         Intrinsics.checkNotNullParameter(entity, "entity");
         return new ClientSyncedEntityHandler.ClientSyncedEntity(entity, timeStamp);
      }

      // $VF: synthetic method
      public static ClientSyncedEntityHandler.ClientSyncedEntity copy$default(
         ClientSyncedEntityHandler.ClientSyncedEntity var0, Entity var1, long var2, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.entity;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.timeStamp;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "ClientSyncedEntity(entity=" + this.entity + ", timeStamp=" + this.timeStamp + ")";
      }

      @Override
      public int hashCode() {
         int result = this.entity.hashCode();
         return result * 31 + Long.hashCode(this.timeStamp);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ClientSyncedEntityHandler.ClientSyncedEntity var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.entity, var2.entity) ? false : this.timeStamp == var2.timeStamp;
         }
      }
   }

      public static final class ClientSyncedPlayer {
      private final long timeStamp;
      @NotNull
      private final UUID uuid;
      @NotNull
      private final Vec3 pos;
      @NotNull
      private final String name;
      private final boolean onVehicle;
      private final boolean isDriver;

      public ClientSyncedPlayer(long timeStamp, @NotNull UUID uuid, @NotNull Vec3 pos, @NotNull String name, boolean onVehicle, boolean isDriver) {
         super();
         Intrinsics.checkNotNullParameter(uuid, "uuid");
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(name, "name");
         this.timeStamp = timeStamp;
         this.uuid = uuid;
         this.pos = pos;
         this.name = name;
         this.onVehicle = onVehicle;
         this.isDriver = isDriver;
      }

      public final long getTimeStamp() {
         return this.timeStamp;
      }

      @NotNull
      public final UUID getUuid() {
         return this.uuid;
      }

      @NotNull
      public final Vec3 getPos() {
         return this.pos;
      }

      @NotNull
      public final String getName() {
         return this.name;
      }

      public final boolean getOnVehicle() {
         return this.onVehicle;
      }

      public final boolean isDriver() {
         return this.isDriver;
      }

      public final long component1() {
         return this.timeStamp;
      }

      @NotNull
      public final UUID component2() {
         return this.uuid;
      }

      @NotNull
      public final Vec3 component3() {
         return this.pos;
      }

      @NotNull
      public final String component4() {
         return this.name;
      }

      public final boolean component5() {
         return this.onVehicle;
      }

      public final boolean component6() {
         return this.isDriver;
      }

      @NotNull
      public final ClientSyncedEntityHandler.ClientSyncedPlayer copy(
         long timeStamp, @NotNull UUID uuid, @NotNull Vec3 pos, @NotNull String name, boolean onVehicle, boolean isDriver
      ) {
         Intrinsics.checkNotNullParameter(uuid, "uuid");
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(name, "name");
         return new ClientSyncedEntityHandler.ClientSyncedPlayer(timeStamp, uuid, pos, name, onVehicle, isDriver);
      }

      // $VF: synthetic method
      public static ClientSyncedEntityHandler.ClientSyncedPlayer copy$default(
         ClientSyncedEntityHandler.ClientSyncedPlayer var0, long var1, UUID var3, Vec3 var4, String var5, boolean var6, boolean var7, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.timeStamp;
         }

         if ((var8 & 2) != 0) {
            var3 = var0.uuid;
         }

         if ((var8 & 4) != 0) {
            var4 = var0.pos;
         }

         if ((var8 & 8) != 0) {
            var5 = var0.name;
         }

         if ((var8 & 16) != 0) {
            var6 = var0.onVehicle;
         }

         if ((var8 & 32) != 0) {
            var7 = var0.isDriver;
         }

         return var0.copy(var1, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "ClientSyncedPlayer(timeStamp="
            + this.timeStamp
            + ", uuid="
            + this.uuid
            + ", pos="
            + this.pos
            + ", name="
            + this.name
            + ", onVehicle="
            + this.onVehicle
            + ", isDriver="
            + this.isDriver
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Long.hashCode(this.timeStamp);
         result = result * 31 + this.uuid.hashCode();
         result = result * 31 + this.pos.hashCode();
         result = result * 31 + this.name.hashCode();
         result = result * 31 + Boolean.hashCode(this.onVehicle);
         return result * 31 + Boolean.hashCode(this.isDriver);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ClientSyncedEntityHandler.ClientSyncedPlayer var2)) {
            return false;
         } else if (this.timeStamp != var2.timeStamp) {
            return false;
         } else if (!Intrinsics.areEqual(this.uuid, var2.uuid)) {
            return false;
         } else if (!Intrinsics.areEqual(this.pos, var2.pos)) {
            return false;
         } else if (!Intrinsics.areEqual(this.name, var2.name)) {
            return false;
         } else {
            return this.onVehicle != var2.onVehicle ? false : this.isDriver == var2.isDriver;
         }
      }
   }

      public static final class SyncedKey {
      @NotNull
      private final ResourceLocation dim;
      private final int id;
      private final boolean friendly;

      public SyncedKey(@NotNull ResourceLocation dim, int id, boolean friendly) {
         super();
         Intrinsics.checkNotNullParameter(dim, "dim");
         this.dim = dim;
         this.id = id;
         this.friendly = friendly;
      }

      @NotNull
      public final ResourceLocation getDim() {
         return this.dim;
      }

      public final int getId() {
         return this.id;
      }

      public final boolean getFriendly() {
         return this.friendly;
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.dim;
      }

      public final int component2() {
         return this.id;
      }

      public final boolean component3() {
         return this.friendly;
      }

      @NotNull
      public final ClientSyncedEntityHandler.SyncedKey copy(@NotNull ResourceLocation dim, int id, boolean friendly) {
         Intrinsics.checkNotNullParameter(dim, "dim");
         return new ClientSyncedEntityHandler.SyncedKey(dim, id, friendly);
      }

      // $VF: synthetic method
      public static ClientSyncedEntityHandler.SyncedKey copy$default(
         ClientSyncedEntityHandler.SyncedKey var0, ResourceLocation var1, int var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.dim;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.id;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.friendly;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "SyncedKey(dim=" + this.dim + ", id=" + this.id + ", friendly=" + this.friendly + ")";
      }

      @Override
      public int hashCode() {
         int result = this.dim.hashCode();
         result = result * 31 + Integer.hashCode(this.id);
         return result * 31 + Boolean.hashCode(this.friendly);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ClientSyncedEntityHandler.SyncedKey var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.dim, var2.dim)) {
            return false;
         } else {
            return this.id != var2.id ? false : this.friendly == var2.friendly;
         }
      }
   }

      public static final class SyncedPlayerKey {
      @NotNull
      private final ResourceLocation dim;
      @NotNull
      private final UUID uuid;

      public SyncedPlayerKey(@NotNull ResourceLocation dim, @NotNull UUID uuid) {
         super();
         Intrinsics.checkNotNullParameter(dim, "dim");
         Intrinsics.checkNotNullParameter(uuid, "uuid");
         this.dim = dim;
         this.uuid = uuid;
      }

      @NotNull
      public final ResourceLocation getDim() {
         return this.dim;
      }

      @NotNull
      public final UUID getUuid() {
         return this.uuid;
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.dim;
      }

      @NotNull
      public final UUID component2() {
         return this.uuid;
      }

      @NotNull
      public final ClientSyncedEntityHandler.SyncedPlayerKey copy(@NotNull ResourceLocation dim, @NotNull UUID uuid) {
         Intrinsics.checkNotNullParameter(dim, "dim");
         Intrinsics.checkNotNullParameter(uuid, "uuid");
         return new ClientSyncedEntityHandler.SyncedPlayerKey(dim, uuid);
      }

      // $VF: synthetic method
      public static ClientSyncedEntityHandler.SyncedPlayerKey copy$default(
         ClientSyncedEntityHandler.SyncedPlayerKey var0, ResourceLocation var1, UUID var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.dim;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.uuid;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "SyncedPlayerKey(dim=" + this.dim + ", uuid=" + this.uuid + ")";
      }

      @Override
      public int hashCode() {
         int result = this.dim.hashCode();
         return result * 31 + this.uuid.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ClientSyncedEntityHandler.SyncedPlayerKey var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.dim, var2.dim) ? false : Intrinsics.areEqual(this.uuid, var2.uuid);
         }
      }
   }
}
