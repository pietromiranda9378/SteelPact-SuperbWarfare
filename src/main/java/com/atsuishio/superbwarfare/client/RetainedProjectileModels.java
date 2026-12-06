package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailKind;
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailProviders;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class RetainedProjectileModels {
   @NotNull
   public static final RetainedProjectileModels INSTANCE = new RetainedProjectileModels();
   private static final int MAX_REFERENCES = 2048;
   private static final long MAX_REMOVED_WAIT_TICKS = 400L;
   @NotNull
   private static final LinkedHashMap<UUID, RetainedProjectileModels.Entry> entries = new LinkedHashMap<>();
   @Nullable
   private static ClientLevel world;

   private RetainedProjectileModels() {
   }

   private final void sync(ClientLevel level) {
      if (world != level) {
         entries.clear();
         world = level;
      }
   }

   private final void observe(Entity entity, ClientLevel level) {
      this.sync(level);
      UUID var10000 = entity.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
      if (FlightRoundVisuals.clientSample(var10000, 1.0F).getStatus() == FlightRoundSampleStatus.UNOWNED) {
         var10000 = entity.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
         if (!FlightRoundVisuals.usesNativeClientPresentation(var10000)) {
            return;
         }
      }

      RetainedProjectileModels.Entry old = entries.get(entity.getUUID());
      if (old != null) {
         old.setEntity(entity);
      } else {
         while (entries.size() >= 2048) {
            LinkedHashMap var5 = entries;
            Set var10001 = entries.keySet();
            Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
            var5.remove(CollectionsKt.first(var10001));
         }

         entries.put(entity.getUUID(), new RetainedProjectileModels.Entry(entity, null, false, 6, null));
      }
   }

   @SubscribeEvent
   public static void __sub_joined_1(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.joined(event);
   }

   public final void joined(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Level var3 = event.getLevel();
      ClientLevel var10000 = var3 instanceof ClientLevel ? (ClientLevel)var3 : null;
      if ((var3 instanceof ClientLevel ? (ClientLevel)var3 : null) != null) {
         ClientLevel level = var10000;
         Entity var10001 = event.getEntity();
         Intrinsics.checkNotNullExpressionValue(var10001, "getEntity(...)");
         this.observe(var10001, level);
      }
   }

   @SubscribeEvent
   public static void __sub_left_2(@NotNull EntityLeaveLevelEvent event) {
      INSTANCE.left(event);
   }

   public final void left(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Level var3 = event.getLevel();
      ClientLevel var10000 = var3 instanceof ClientLevel ? (ClientLevel)var3 : null;
      if ((var3 instanceof ClientLevel ? (ClientLevel)var3 : null) != null) {
         ClientLevel level = var10000;
         Entity var10001 = event.getEntity();
         Intrinsics.checkNotNullExpressionValue(var10001, "getEntity(...)");
         this.observe(var10001, level);
         RetainedProjectileModels.Entry var4 = entries.get(event.getEntity().getUUID());
         if (var4 != null) {
            var4.setRemovedAt(level.getGameTime());
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void __sub_render_3(@NotNull RenderLevelStageEvent event) {
      INSTANCE.render(event);
   }

   public final void render(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_ENTITIES)) {
         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = mc.level;
         this.sync(level);
         if (level != null && !entries.isEmpty()) {
            Vec3 camera = event.getCamera().getPosition();
            BufferSource buffers = mc.renderBuffers().bufferSource();
            boolean drew = false;
            Iterator iterator = entries.entrySet().iterator();

            while (iterator.hasNext()) {
               Object var10000 = iterator.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               var10000 = ((Map.Entry)var10000).getValue();
               Intrinsics.checkNotNullExpressionValue(var10000, "component2(...)");
               RetainedProjectileModels.Entry entry = (RetainedProjectileModels.Entry)var10000;
               Entity entity = entry.getEntity();
               if (entity.level() == level) {
                  var10000 = entry.getRemovedAt();
                  boolean var28;
                  if (var10000 != null) {
                     long it = ((Number)var10000).longValue();
                     int $i$a$_let_RetainedProjectileModels$render$1 = 0;
                     long particles = level.getGameTime() - it;
                     var28 = 0L <= particles ? particles >= 401L : true;
                  } else {
                     var28 = false;
                  }

                  if (!var28) {
                     if (ClientProjectileTerrainImpacts.ended(entity)) {
                        iterator.remove();
                        continue;
                     }

                     var10000 = entity.getUUID();
                     Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
                     FlightRoundClientSample sample = FlightRoundVisuals.clientSample((UUID)var10000, event.getPartialTick());
                     if (entity instanceof SmallRocketEntity && !entry.getBurstShown() && !ProjectileTrailProviders.suppressesNativeLaunchFx(entity)) {
                        var10000 = ((SmallRocketEntity)entity).getUUID();
                        Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
                        boolean nativeFallback = FlightRoundVisuals.usesNativeClientPresentation((UUID)var10000);
                        boolean nativeBurst = nativeFallback && entity.tickCount == 3 && !((SmallRocketEntity)entity).isRemoved();
                        if (nativeBurst) {
                           FlightRoundSampleStatus var10002 = FlightRoundSampleStatus.ACTIVE;
                           Vec3 var10003 = entity.position();
                           Intrinsics.checkNotNullExpressionValue(var10003, "position(...)");
                           Vec3 var10004 = ((SmallRocketEntity)entity).getDeltaMovement();
                           Intrinsics.checkNotNullExpressionValue(var10004, "getDeltaMovement(...)");
                           var10000 = new FlightRoundClientSample(var10002, var10003, var10004, 3.0);
                        } else {
                           var10000 = ((SmallRocketEntity)entity).getUUID();
                           Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
                           var10000 = FlightRoundVisuals.clientAgeSample((UUID)var10000, event.getPartialTick(), 3.0);
                        }

                        FlightRoundClientSample due = (FlightRoundClientSample)var10000;
                        if (nativeBurst) {
                           FlightRoundSampleStatus var36 = FlightRoundSampleStatus.ACTIVE;
                           Vec3 var37 = new Vec3(entity.xo, entity.yo, entity.zo);
                           Vec3 var38 = ((SmallRocketEntity)entity).getDeltaMovement();
                           Intrinsics.checkNotNullExpressionValue(var38, "getDeltaMovement(...)");
                           var10000 = new FlightRoundClientSample(var36, var37, var38, 2.0);
                        } else {
                           var10000 = ((SmallRocketEntity)entity).getUUID();
                           Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
                           var10000 = FlightRoundVisuals.clientAgeSample((UUID)var10000, event.getPartialTick(), 2.0);
                        }

                        FlightRoundClientSample origin = (FlightRoundClientSample)var10000;
                        List particles = RocketLaunchCloud.INSTANCE.particles(due, origin, () -> RetainedProjectileModels.render$lambda$1(level));
                        if (!particles.isEmpty()) {
                           entry.setBurstShown(true);

                           for (RocketLaunchCloud.Particle particle : (java.lang.Iterable<RocketLaunchCloud.Particle>)(particles)) {
                              SimpleParticleType type = particle.getCampfire() ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.CLOUD;
                              level.addParticle(
                                 (ParticleOptions)type,
                                 true,
                                 particle.getPosition().x,
                                 particle.getPosition().y,
                                 particle.getPosition().z,
                                 particle.getVelocity().x,
                                 particle.getVelocity().y,
                                 particle.getVelocity().z
                              );
                           }
                        }
                     }

                     if (sample.getStatus() == FlightRoundSampleStatus.UNOWNED && entity instanceof SmallRocketEntity) {
                        var10000 = ((SmallRocketEntity)entity).getUUID();
                        Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
                        if (FlightRoundVisuals.usesNativeClientPresentation((UUID)var10000) && entity.tickCount < 3 && !((SmallRocketEntity)entity).isRemoved()
                           )
                         {
                           continue;
                        }
                     }

                     if (sample.getStatus() != FlightRoundSampleStatus.ENDED && sample.getStatus() != FlightRoundSampleStatus.UNOWNED) {
                        if (entity instanceof SmallRocketEntity) {
                           ProjectileTrailProviders.emit((FastThrowableProjectile)entity, ProjectileTrailKind.MEDIUM);
                        } else if (entity instanceof MediumRocketEntity) {
                           ProjectileTrailProviders.emit((FastThrowableProjectile)entity, ProjectileTrailKind.LARGE);
                        }

                        if (sample.getStatus() == FlightRoundSampleStatus.ACTIVE && entity.isRemoved() && level.getEntity(entity.getId()) != entity) {
                           EntityRenderer renderer = mc.getEntityRenderDispatcher().getRenderer(entity);
                           Vec3 dispatcherPosition = entity.getPosition(event.getPartialTick());
                           event.getPoseStack().pushPose();

                           try {
                              event.getPoseStack().translate(dispatcherPosition.x - camera.x, dispatcherPosition.y - camera.y, dispatcherPosition.z - camera.z);
                              renderer.render(
                                 entity,
                                 entity.getYRot(),
                                 event.getPartialTick(),
                                 event.getPoseStack(),
                                 (MultiBufferSource)buffers,
                                 renderer.getPackedLightCoords(entity, event.getPartialTick())
                              );
                              drew = true;
                           } finally {
                              event.getPoseStack().popPose();
                           }
                        }
                     } else {
                        iterator.remove();
                     }
                     continue;
                  }
               }

               iterator.remove();
            }

            if (drew) {
               buffers.endBatch();
            }
         }
      }
   }

   private static final double render$lambda$1(ClientLevel $level) {
      return $level.random.nextGaussian();
   }

      private static final class Entry {
      @NotNull
      private Entity entity;
      @Nullable
      private Long removedAt;
      private boolean burstShown;

      public Entry(@NotNull Entity entity, @Nullable Long removedAt, boolean burstShown) {
         super();
         Intrinsics.checkNotNullParameter(entity, "entity");
         this.entity = entity;
         this.removedAt = removedAt;
         this.burstShown = burstShown;
      }

      // $VF: synthetic method
      public Entry(Entity var1, Long var2, boolean var3, int var4, DefaultConstructorMarker var5) {
      this(var1, ((var4 & 2) != 0 ? (null) : var2), ((var4 & 4) != 0 ? (false) : var3));
   }

      @NotNull
      public final Entity getEntity() {
         return this.entity;
      }

      public final void setEntity(@NotNull Entity var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.entity = var1;
      }

      @Nullable
      public final Long getRemovedAt() {
         return this.removedAt;
      }

      public final void setRemovedAt(@Nullable Long var1) {
         this.removedAt = var1;
      }

      public final boolean getBurstShown() {
         return this.burstShown;
      }

      public final void setBurstShown(boolean var1) {
         this.burstShown = var1;
      }

      @NotNull
      public final Entity component1() {
         return this.entity;
      }

      @Nullable
      public final Long component2() {
         return this.removedAt;
      }

      public final boolean component3() {
         return this.burstShown;
      }

      @NotNull
      public final RetainedProjectileModels.Entry copy(@NotNull Entity entity, @Nullable Long removedAt, boolean burstShown) {
         Intrinsics.checkNotNullParameter(entity, "entity");
         return new RetainedProjectileModels.Entry(entity, removedAt, burstShown);
      }

      // $VF: synthetic method
      public static RetainedProjectileModels.Entry copy$default(
         RetainedProjectileModels.Entry var0, Entity var1, Long var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.entity;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.removedAt;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.burstShown;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Entry(entity=" + this.entity + ", removedAt=" + this.removedAt + ", burstShown=" + this.burstShown + ")";
      }

      @Override
      public int hashCode() {
         int result = this.entity.hashCode();
         result = result * 31 + (this.removedAt == null ? 0 : this.removedAt.hashCode());
         return result * 31 + Boolean.hashCode(this.burstShown);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RetainedProjectileModels.Entry var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.entity, var2.entity)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.removedAt, var2.removedAt) ? false : this.burstShown == var2.burstShown;
         }
      }
   }
}
