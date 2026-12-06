package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.network.message.receive.ProjectileProfileTableMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileProfileTable {
   @NotNull
   public static final ProjectileProfileTable INSTANCE = new ProjectileProfileTable();
   private static final Map<ResolvedProjectileProfile, Integer> handles = Collections.synchronizedMap(new WeakHashMap<>());
   @NotNull
   private static final HashMap<CompoundTag, Integer> byContent = new HashMap<>();
   @NotNull
   private static final Int2ObjectOpenHashMap<CompoundTag> snapshots = new Int2ObjectOpenHashMap();
   @NotNull
   private static final AtomicInteger nextHandle = new AtomicInteger(1);
   private static final int MAX_CONTENTS = 65536;
   private static final Map<ServerGamePacketListenerImpl, IntOpenHashSet> sent = Collections.synchronizedMap(new WeakHashMap<>());
   @NotNull
   private static final Int2ObjectOpenHashMap<ResolvedProjectileProfile> received = new Int2ObjectOpenHashMap();

   private ProjectileProfileTable() {
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final int handleOf(@NotNull ResolvedProjectileProfile profile) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Map var10000 = handles;
      Intrinsics.checkNotNullExpressionValue(handles, "handles");
      Map $this$getOrPut$iv = var10000;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(profile);
      if (value$iv == null) {
         int $i$a$_getOrPut_ProjectileProfileTable$handleOf$1 = 0;
         CompoundTag snapshot = ProjectileProfiles.presentationSnapshot(profile);
         HashMap var6 = byContent;
         Integer var20;
         synchronized (var6) {
            int $i$a$_synchronized_ProjectileProfileTable$handleOf$1$1 = 0;
            if (byContent.size() >= 65536) {
               byContent.clear();
               snapshots.clear();
            }

            Map $this$getOrPut$ivx = byContent;
            int $i$f$getOrPutx = 0;
            Object value$ivx = $this$getOrPut$ivx.get(snapshot);
            if (value$ivx == null) {
               int $i$a$_getOrPut_ProjectileProfileTable$handleOf$1$1$1 = 0;
               int var12 = nextHandle.getAndIncrement();
               int $i$a$_also_ProjectileProfileTable$handleOf$1$1$1$1 = 0;
               snapshots.put(var12, snapshot);
               Object answer$iv = var12;
               $this$getOrPut$ivx.put(snapshot, answer$iv);
               var10000 = (Map)answer$iv;
            } else {
               var10000 = (Map)value$ivx;
            }

            Integer var17 = ((Number)var10000).intValue();
            var20 = var17;
         }

         Object answer$iv = var20;
         $this$getOrPut$iv.put(profile, answer$iv);
         var10000 = (Map)answer$iv;
      } else {
         var10000 = (Map)value$iv;
      }

      return ((Number)var10000).intValue();
   }

   // $VF: Extended synchronized range to monitorexit
   private final CompoundTag snapshotOf(int handle) {
      HashMap var2 = byContent;
      synchronized (var2) {
         int $i$a$_synchronized_ProjectileProfileTable$snapshotOf$1 = 0;
         return (CompoundTag)snapshots.get(handle);
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final void ensureSent(@NotNull ServerPlayer player, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(entity, "entity");
      ProfiledProjectile var10000 = entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null;
      if ((entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null) != null) {
         ResolvedProjectileProfile var16 = var10000.getResolvedProjectileProfile();
         if (var16 != null) {
            ResolvedProjectileProfile profile = var16;
            int handle = handleOf(profile);
            Map var17 = sent;
            Intrinsics.checkNotNullExpressionValue(sent, "sent");
            Map var6 = var17;
            IntOpenHashSet var20;
            synchronized (var6) {
               int $i$a$_synchronized_ProjectileProfileTable$ensureSent$held$1 = 0;
               Map var18 = sent;
               Intrinsics.checkNotNullExpressionValue(sent, "sent");
               Map $this$getOrPut$iv = var18;
               Object key$iv = player.connection;
               int $i$f$getOrPut = 0;
               Object value$iv = $this$getOrPut$iv.get(key$iv);
               Object var19;
               if (value$iv == null) {
                  int $i$a$_getOrPut_ProjectileProfileTable$ensureSent$held$1$1 = 0;
                  Object answer$iv = new IntOpenHashSet();
                  $this$getOrPut$iv.put(key$iv, answer$iv);
                  var19 = answer$iv;
               } else {
                  var19 = value$iv;
               }

               IntOpenHashSet var14 = (IntOpenHashSet)var19;
               var20 = var14;
            }

            IntOpenHashSet held = var20;
            if (!held.add(handle)) {
               return;
            }

            CompoundTag var21 = INSTANCE.snapshotOf(handle);
            if (var21 == null) {
               var21 = ProjectileProfiles.presentationSnapshot(profile);
            }

            CompoundTag snapshot = var21;
            MinecraftUtil.sendPacketTo((Player)player, new ProjectileProfileTableMessage(handle, (Tag)snapshot));
            return;
         }
      }
   }

   @JvmStatic
   public static final void receive(int handle, @NotNull Tag snapshot) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      CompoundTag var10000 = snapshot instanceof CompoundTag ? (CompoundTag)snapshot : null;
      if ((snapshot instanceof CompoundTag ? (CompoundTag)snapshot : null) != null) {
         CompoundTag tag = var10000;
         ResourceLocation var5 = ResourceLocation.tryParse(tag.getString("Id"));
         if (var5 != null) {
            ResourceLocation id = var5;
            ResolvedProjectileProfile var6 = ProjectileProfiles.readPresentationSnapshot(tag, id);
            if (var6 != null) {
               ResolvedProjectileProfile profile = var6;
               received.put(handle, profile);
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final ResolvedProjectileProfile received(int handle) {
      return handle > 0 ? (ResolvedProjectileProfile)received.get(handle) : null;
   }

   @EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
      public static final class ClientLifecycle {
      @NotNull
      public static final ProjectileProfileTable.ClientLifecycle INSTANCE = new ProjectileProfileTable.ClientLifecycle();

      private ClientLifecycle() {
      }

      @SubscribeEvent
      public static void __sub_logout_1(@NotNull LoggingOut event) {
         INSTANCE.logout(event);
      }

      public final void logout(@NotNull LoggingOut event) {
         Intrinsics.checkNotNullParameter(event, "event");
         ProjectileProfileTable.received.clear();
      }
   }
}
