package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleHandoff;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore;
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.receive.FarVehicleFrameMessage;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FarVehicleClient {
   @NotNull
   public static final FarVehicleClient INSTANCE = new FarVehicleClient();
   @NotNull
   private static final FarVehicleStore store = new FarVehicleStore();
   @NotNull
   private static final FarVehicleHandoff handoff = new FarVehicleHandoff();
   @Nullable
   private static ClientLevel level;
   private static long clock;
   @NotNull
   private static final HashMap<Integer, FarVehicleClient.Copy> copies = new HashMap<>();
   @NotNull
   private static final HashSet<String> unsupportedTypes = new HashSet<>();

   private FarVehicleClient() {
   }

   @NotNull
   public final FarVehicleStore getStore() {
      return store;
   }

   @NotNull
   public static final java.util.List<VehicleEntity> getFarVehicleEntities() {
      ClientLevel current = level;
      if (copies.isEmpty()) {
         return java.util.Collections.emptyList();
      }
      java.util.ArrayList<VehicleEntity> list = new java.util.ArrayList<>(copies.size());
      for (FarVehicleClient.Copy copy : copies.values()) {
         VehicleEntity entity = copy.getEntity();
         if (entity != null && (current == null || current.getEntity(entity.getId()) == null)) {
            list.add(entity);
         }
      }
      return list;
   }

   public final double time(float partialTick) {
      return (double)clock + partialTick;
   }

   // $VF: synthetic method
   public static double time$default(FarVehicleClient var0, float var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = 0.0F;
      }

      return var0.time(var1);
   }

   @NotNull
   public final AABB renderBounds(@NotNull VehicleEntity vehicle, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      VehicleChassisPresentation presentation = this.renderPresentation(vehicle, partialTick, vehicle.resolveChassisPresentation(partialTick));
      AABB var10000 = vehicle.getBoundingBox().move(presentation.getAnchor().subtract(vehicle.position()));
      Intrinsics.checkNotNullExpressionValue(var10000, "move(...)");
      return var10000;
   }

   public final void clear() {
      FarEffectsClient.clear();
      FarTerrainClient.clear();
      Collection var10000 = copies.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      Iterable $this$forEach$iv = var10000;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         FarVehicleClient.Copy it = (FarVehicleClient.Copy)element$iv;
         int $i$a$_forEach_FarVehicleClient$clear$1 = 0;
         FarVehicleCopies.INSTANCE.remove(it.getEntity());
      }

      copies.clear();
      unsupportedTypes.clear();
      store.clear();
      handoff.clear();
      level = null;
      clock = 0L;
   }

   @Nullable
   public final ClientLevel currentLevel() {
      ClientLevel current = Minecraft.getInstance().level;
      if (current != level) {
         this.clear();
         level = current;
      }

      return current;
   }

   @NotNull
   public final VehicleChassisPresentation renderPresentation(
      @NotNull VehicleEntity vehicle, float partialTick, @NotNull VehicleChassisPresentation presentation
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(presentation, "presentation");
      if (this.currentLevel() == null) {
         return presentation;
      } else {
         LocalPlayer player = Minecraft.getInstance().player;
         if ((Boolean)FarVehicleRenderConfig.ENABLED.get() && (player == null || !vehicle.hasPassenger((Entity)player))) {
            boolean copy;
            double renderTick;
            FarVehicleHandoff.ClockOverlap var19;
            copy = FarVehicleCopies.isCopy(vehicle);
            renderTick = this.time(partialTick);
            label49:
            if (!copy
               && presentation.getMode() == VehicleChassisPresentation.Mode.LEGACY
               && vehicle.resolveVehicleFlightStrategy() == null
               && vehicle.getVehiclePositionInterpolationSteps() > 0) {
               FarVehicleStore.Entry var9 = store.get(vehicle.getId());
               if (var9 != null) {
                  int $i$a$_takeIf_FarVehicleClient$renderPresentation$overlap$1 = 0;
                  FarVehicleStore.Entry var10 = Intrinsics.areEqual(var9.getCurrent().getUuid(), vehicle.getUUID().toString())
                        && Intrinsics.areEqual(var9.getCurrent().getType(), BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString())
                        && Intrinsics.areEqual(var9.getCurrent().getOverrideData(), vehicle.getOverride())
                        && renderTick >= var9.getReceivedTick()
                        && renderTick - var9.getReceivedTick() <= 2.0 * var9.getInterval()
                     ? var9
                     : null;
                  if (var10 != null) {
                     $i$a$_takeIf_FarVehicleClient$renderPresentation$overlap$1 = 0;
                     FarVehicleStore.Entry segment = FarVehicleStore.Companion.segment(var10, renderTick);
                     float a = FarVehicleStore.Companion.alpha(segment, renderTick);
                     FarVehicleSnapshot from = segment.getPrevious();
                     FarVehicleSnapshot to = segment.getCurrent();
                     var19 = new FarVehicleHandoff.ClockOverlap(
                        new Vec3(Mth.lerp(a, from.getX(), to.getX()), Mth.lerp(a, from.getY(), to.getY()), Mth.lerp(a, from.getZ(), to.getZ())),
                        Mth.rotLerp(a, from.getYaw(), to.getYaw()),
                        new Vec3(var10.getCurrent().getX(), var10.getCurrent().getY(), var10.getCurrent().getZ()),
                        vehicle.getVehiclePositionTarget()
                     );
                     break label49;
                  }
               }

               var19 = null;
            } else {
               var19 = null;
            }

            FarVehicleHandoff.ClockOverlap overlap = var19;
            FarVehicleHandoff var20 = handoff;
            UUID var21 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var21, "getUUID(...)");
            return var20.sample(
               var21, vehicle.getId() + ":" + vehicle.getType().getDescriptionId() + ":" + vehicle.getOverride(), copy, renderTick, presentation, overlap
            );
         } else {
            FarVehicleHandoff var10000 = handoff;
            UUID var10001 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
            var10000.forget(var10001);
            return presentation;
         }
      }
   }

   public final void receive(@NotNull FarVehicleFrameMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      ClientLevel var10000 = this.currentLevel();
      if (var10000 != null) {
         ClientLevel current = var10000;
         if (Intrinsics.areEqual(message.getDimension(), current.dimension().location().toString())) {
            if (FarTerrainClient.INSTANCE.acceptFrame(message.getTerrainToken(), message.getTerrainRevision())) {
               if (store.accept(
                  message.getSession(),
                  message.getSequence(),
                  message.getServerTick(),
                  message.getInterval(),
                  message.getRange(),
                  message.getPartIndex(),
                  message.getPartCount(),
                  message.getVehicles(),
                  clock
               )) {
                  FarTerrainClient.INSTANCE.frameCommitted(message.getTerrainRevision());
                  this.prune();
                  long var4 = current.getGameTime();
                  Object[] var3 = new Object[]{
                     "sequence",
                     message.getSequence(),
                     "vehicles",
                     store.values().size(),
                     "range",
                     store.getRangeBlocks(),
                     "server_tick",
                     message.getServerTick(),
                     "receipt_tick",
                     clock,
                     "interval",
                     message.getInterval()
                  };
                  EliteDiagnostics.recordClient(var4, "far_render", "FRAME_COMMITTED", var3);
               }
            }
         }
      }
   }

   private final void prune() {
      Iterator iterator = copies.entrySet().iterator();

      while (iterator.hasNext()) {
         Entry var2 = (Entry)iterator.next();
         int id = ((Number)var2.getKey()).intValue();
         FarVehicleClient.Copy copy = (FarVehicleClient.Copy)var2.getValue();
         if (!unsupportedTypes.contains(copy.getIdentity().getType())) {
            boolean var6;
            label23: {
               FarVehicleStore.Entry var10000 = store.get(id);
               if (var10000 != null) {
                  FarVehicleSnapshot var5 = var10000.getCurrent();
                  if (var5 != null) {
                     var6 = var5.sameIdentity(copy.getIdentity());
                     break label23;
                  }
               }

               var6 = false;
            }

            if (var6) {
               continue;
            }
         }

         FarVehicleCopies.INSTANCE.remove(copy.getEntity());
         iterator.remove();
      }
   }

   public final boolean shouldUseRenderCopy(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      ClientLevel var10000 = this.currentLevel();
      if (var10000 == null) {
         return false;
      } else {
         ClientLevel current = var10000;
         if (vehicle.level() == current && !FarVehicleCopies.isCopy(vehicle) && (Boolean)FarVehicleRenderConfig.ENABLED.get() && FarTerrainClient.ready()) {
            FarVehicleStore.Entry var12 = store.get(vehicle.getId());
            if (var12 != null) {
               FarVehicleSnapshot var13 = var12.getCurrent();
               if (var13 != null) {
                  FarVehicleSnapshot snapshot = var13;
                  boolean matching = !unsupportedTypes.contains(snapshot.getType())
                     && Intrinsics.areEqual(snapshot.getUuid(), vehicle.getStringUUID())
                     && Intrinsics.areEqual(snapshot.getType(), BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString())
                     && Intrinsics.areEqual(snapshot.getOverrideData(), vehicle.getOverride());
                  ChunkPos chunk = vehicle.chunkPosition();
                  FarVehicleClient var14 = this;
                  boolean var10001 = current.getChunkSource().getChunkNow(chunk.x, chunk.z) != null;
                  boolean var10002 = vehicle.isAlwaysTicking();
                  LocalPlayer var10003 = Minecraft.getInstance().player;
                  boolean var15;
                  if (var10003 != null) {
                     LocalPlayer it = var10003;
                     boolean var10 = var10002;
                     boolean var9 = var10001;
                     int $i$a$_let_FarVehicleClient$shouldUseRenderCopy$1 = 0;
                     boolean var11 = vehicle.hasPassenger((Entity)it);
                     var14 = this;
                     var10001 = var9;
                     var10002 = var10;
                     var15 = var11;
                  } else {
                     var15 = false;
                  }

                  return var14.useRenderCopy$superbwarfare(var10001, var10002, var15, matching);
               }
            }

            return false;
         } else {
            return false;
         }
      }
   }

   public final boolean useRenderCopy$superbwarfare(boolean nativeChunkAvailable, boolean alwaysTicking, boolean localPassenger, boolean matchingSnapshot) {
      return matchingSnapshot && !nativeChunkAvailable && !alwaysTicking && !localPassenger;
   }

   @Nullable
   public final VehicleEntity resolve(@NotNull FarVehicleStore.Entry entry, float partialTick) {
      Intrinsics.checkNotNullParameter(entry, "entry");
      ClientLevel var10000 = this.currentLevel();
      if (var10000 == null) {
         return null;
      } else {
         ClientLevel current = var10000;
         FarVehicleSnapshot snapshot = entry.getCurrent();
         if (unsupportedTypes.contains(snapshot.getType())) {
            return null;
         } else {
            Entity real = current.getEntity(snapshot.getId());
            if (real != null) {
               if (!(real instanceof VehicleEntity) || !Intrinsics.areEqual(((VehicleEntity)real).getUUID().toString(), snapshot.getUuid())) {
                  FarVehicleClient.Copy var17 = copies.remove(snapshot.getId());
                  if (var17 != null) {
                     FarVehicleClient.Copy it = var17;
                     int $i$a$_let_FarVehicleClient$resolve$1 = 0;
                     FarVehicleCopies.INSTANCE.remove(it.getEntity());
                  }

                  return null;
               }

               if (!this.shouldUseRenderCopy((VehicleEntity)real)) {
                  FarVehicleClient.Copy var16 = copies.remove(snapshot.getId());
                  if (var16 != null) {
                     FarVehicleClient.Copy it = var16;
                     int $i$a$_let_FarVehicleClient$resolve$2 = 0;
                     FarVehicleCopies.INSTANCE.remove(it.getEntity());
                  }

                  return (VehicleEntity)real;
               }
            }

            FarVehicleClient.Copy copy = copies.get(snapshot.getId());
            if (copy != null && !copy.getIdentity().sameIdentity(snapshot)) {
               FarVehicleCopies.INSTANCE.remove(copy.getEntity());
               copies.remove(snapshot.getId());
               copy = null;
            }

            if (copy == null) {
               EntityType var14 = (EntityType)BuiltInRegistries.ENTITY_TYPE.getOptional(new ResourceLocation(snapshot.getType())).orElse(null);
               if (var14 == null) {
                  return null;
               }

               EntityType type = var14;
               Entity var10 = type.create((Level)current);
               VehicleEntity var15 = var10 instanceof VehicleEntity ? (VehicleEntity)var10 : null;
               if ((var10 instanceof VehicleEntity ? (VehicleEntity)var10 : null) == null) {
                  return null;
               }

               VehicleEntity entity = var15;
               entity.setId(snapshot.getId());
               entity.setUUID(UUID.fromString(snapshot.getUuid()));
               entity.setOverride(snapshot.getOverrideData());
               FarVehicleCopies.INSTANCE.register(entity);
               copy = new FarVehicleClient.Copy(snapshot, entity);
               copies.put(snapshot.getId(), copy);
            }

            FarVehicleCopies.INSTANCE.apply(copy.getEntity(), entry, this.time(partialTick));
            return copy.getEntity();
         }
      }
   }

   public final void renderFailed(@NotNull String type) {
      Intrinsics.checkNotNullParameter(type, "type");
      if (unsupportedTypes.size() < 256) {
         unsupportedTypes.add(type);
      }

      long var10000 = level != null ? level.getGameTime() : clock;
      Object[] var2 = new Object[]{"type", type};
      EliteDiagnostics.recordClient(var10000, "far_render", "RENDER_FAILED", var2);
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && this.currentLevel() != null && !Minecraft.getInstance().isPaused()) {
         int var2 = (int)(clock++);
         FarTerrainClient.INSTANCE.tick();
         store.expire(clock);
         this.prune();
      }
   }

   @SubscribeEvent
   public static void __sub_logout_2(@NotNull LoggingOut event) {
      INSTANCE.logout(event);
   }

   public final void logout(@NotNull LoggingOut event) {
      Intrinsics.checkNotNullParameter(event, "event");
      this.clear();
   }

      private static final class Copy {
      @NotNull
      private final FarVehicleSnapshot identity;
      @NotNull
      private final VehicleEntity entity;

      public Copy(@NotNull FarVehicleSnapshot identity, @NotNull VehicleEntity entity) {
         super();
         Intrinsics.checkNotNullParameter(identity, "identity");
         Intrinsics.checkNotNullParameter(entity, "entity");
         this.identity = identity;
         this.entity = entity;
      }

      @NotNull
      public final FarVehicleSnapshot getIdentity() {
         return this.identity;
      }

      @NotNull
      public final VehicleEntity getEntity() {
         return this.entity;
      }

      @NotNull
      public final FarVehicleSnapshot component1() {
         return this.identity;
      }

      @NotNull
      public final VehicleEntity component2() {
         return this.entity;
      }

      @NotNull
      public final FarVehicleClient.Copy copy(@NotNull FarVehicleSnapshot identity, @NotNull VehicleEntity entity) {
         Intrinsics.checkNotNullParameter(identity, "identity");
         Intrinsics.checkNotNullParameter(entity, "entity");
         return new FarVehicleClient.Copy(identity, entity);
      }

      // $VF: synthetic method
      public static FarVehicleClient.Copy copy$default(FarVehicleClient.Copy var0, FarVehicleSnapshot var1, VehicleEntity var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.identity;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.entity;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Copy(identity=" + this.identity + ", entity=" + this.entity + ")";
      }

      @Override
      public int hashCode() {
         int result = this.identity.hashCode();
         return result * 31 + this.entity.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarVehicleClient.Copy var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.identity, var2.identity) ? false : Intrinsics.areEqual(this.entity, var2.entity);
         }
      }
   }
}
