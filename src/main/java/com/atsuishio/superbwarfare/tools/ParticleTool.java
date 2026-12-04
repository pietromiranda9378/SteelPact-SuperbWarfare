package com.atsuishio.superbwarfare.tools;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.audio.SpatialAudio;
import com.atsuishio.superbwarfare.api.effect.MissilePresentation;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.api.vehicle.render.VehicleDeathEffects;
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareOption;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage;
import com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage;
import com.google.gson.annotations.SerializedName;
import java.lang.annotation.Annotation;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.internal.EnumsKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ParticleTool {
   @NotNull
   public static final ParticleTool INSTANCE = new ParticleTool();
   @NotNull
   private static final LinkedHashMap<ResourceLocation, ExplosionFxHandler> explosionFxHandlers = new LinkedHashMap<>();

   private ParticleTool() {
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final void registerExplosionFxHandler(@NotNull ResourceLocation id, @NotNull ExplosionFxHandler handler) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(handler, "handler");
      LinkedHashMap var2 = explosionFxHandlers;
      synchronized (var2) {
         int $i$a$_synchronized_ParticleTool$registerExplosionFxHandler$1 = 0;
         explosionFxHandlers.put(id, handler);
         Unit var5 = Unit.INSTANCE;
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final boolean unregisterExplosionFxHandler(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      LinkedHashMap var1 = explosionFxHandlers;
      synchronized (var1) {
         int $i$a$_synchronized_ParticleTool$unregisterExplosionFxHandler$1 = 0;
         return explosionFxHandlers.remove(id) != null;
      }
   }

   @JvmStatic
   public static final <T extends ParticleOptions> void sendParticle(
      @NotNull ServerLevel level,
      @NotNull T particle,
      double x,
      double y,
      double z,
      int count,
      double xOffset,
      double yOffset,
      double zOffset,
      double speed,
      boolean force
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(particle, "particle");
      List players = level.players();
      NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "fx.particle_fanout", count, players.size(), 0, 0, 0L, 56, null);

      for (ServerPlayer serverPlayer : players) {
         Intrinsics.checkNotNull(serverPlayer);
         sendParticle(level, particle, x, y, z, count, xOffset, yOffset, zOffset, speed, force, serverPlayer);
      }
   }

   @JvmStatic
   public static final <T extends ParticleOptions> void sendParticle(
      @NotNull ServerLevel level,
      @NotNull T particle,
      double x,
      double y,
      double z,
      int count,
      double xOffset,
      double yOffset,
      double zOffset,
      double speed,
      boolean force,
      @NotNull ServerPlayer viewer
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(particle, "particle");
      Intrinsics.checkNotNullParameter(viewer, "viewer");
      UUID var10000 = viewer.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
      if (VehicleDeathEffects.allowsFullFx(var10000)) {
         if (particle.getType() != ModParticleTypes.FIRE_STAR.get()) {
            level.sendParticles(viewer, particle, force, x, y, z, count, xOffset, yOffset, zOffset, speed);
         }
      }
   }

   @JvmStatic
   public static final void spawnExplosionParticles(@Nullable ParticleTool.ParticleType type, @NotNull Level level, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      ExplosionFxContext var10001;
      ParticleTool.ParticleType var10009 = type;
      if (type == null) {
         var10009 = ParticleTool.ParticleType.MINI;
      }

      var10001 = new ExplosionFxContext(null, null, pos, pos, 0.0F, true, var10009, null, null, 0.0F, 512, null);
      dispatchExplosionFx(level, var10001);
   }

   @JvmStatic
   public static final void dispatchExplosionFx(@NotNull Level level, @NotNull ExplosionFxContext context) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(context, "context");
      if (context.getEmitFx()) {
         Entity excluded = context.getDirectSource();
         VehicleEntity source = excluded instanceof VehicleEntity ? (VehicleEntity)excluded : null;
         Set excludedx = !(level instanceof ServerLevel) || source == null || !(source.getHealth() <= 0.0F) && !source.isWreck()
            ? null
            : VehicleDeathEffects.INSTANCE.exclusionsFor(source);
         VehicleDeathEffects.INSTANCE.withRetainedAircraft(source, () -> ParticleTool.dispatchExplosionFx$lambda$3(excluded, level, context));
      }
   }

   public final boolean usesFallbackMissileBurst$superbwarfare(@NotNull ExplosionFxContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      return context.getFireballRadius() <= 0.0F && context.getRadius() > 0.0F;
   }

   // $VF: Extended synchronized range to monitorexit
   private final void dispatchExplosionFxToAudience(Level level, ExplosionFxContext context) {
      ParticleTool.ParticleType var10000;
      label102: {
         Entity type = context.getDirectSource();
         VehicleEntity vehicle = type instanceof VehicleEntity ? (VehicleEntity)type : null;
         if (vehicle != null && (vehicle.getHealth() <= 0.0F || vehicle.isWreck())) {
            ParticleTool.ParticleType[] handlers = new ParticleTool.ParticleType[]{ParticleTool.ParticleType.HUGE, ParticleTool.ParticleType.GIANT};
            if (SetsKt.setOf(handlers).contains(context.getParticleType())) {
               var10000 = ParticleTool.ParticleType.LARGE;
               break label102;
            }
         }

         var10000 = context.getParticleType();
      }

      ParticleTool.ParticleType type = var10000;
      if (MissilePresentation.impact(level, context.getParticlePosition(), context.getDirectSource(), context.getRadius())) {
         playExplosionSound(level, context.getParticlePosition(), type);
      } else {
         if (level instanceof ServerLevel) {
            FarTerrainServer.rememberEffect((ServerLevel)level, context.getParticlePosition(), Math.max(8.0, context.getRadius() * 2.0));
         }

         LinkedHashMap var7 = explosionFxHandlers;
         List var18;
         synchronized (var7) {
            int $i$a$_synchronized_ParticleTool$dispatchExplosionFxToAudience$handlers$1 = 0;
            List var16 = MapsKt.toList(explosionFxHandlers);
            var18 = var16;
         }

         for (Pair var15 : var18) {
            ResourceLocation id = (ResourceLocation)var15.component1();
            ExplosionFxHandler handler = (ExplosionFxHandler)var15.component2();

            try {
               if (handler.handle(level, context)) {
                  return;
               }
            } catch (RuntimeException var11) {
               Mod.LOGGER.warn("Explosion FX handler {} failed for {}", id, context.getDirectSource(), var11);
            }
         }

         if (this.usesFallbackMissileBurst$superbwarfare(context)
            && MissilePresentation.effect(level, context.getParticlePosition(), context.getRadius(), false)) {
            playExplosionSound(level, context.getParticlePosition(), type);
         } else {
            switch (type) {
               case MINI:
                  spawnMiniExplosionParticles(level, context.getParticlePosition(), context.getFireballRadius() <= 0.0F);
                  break;
               case SMALL:
                  spawnSmallExplosionParticles(level, context.getParticlePosition(), context.getFireballRadius() <= 0.0F);
                  break;
               case MEDIUM:
                  spawnMediumExplosionParticles(level, context.getParticlePosition(), context.getFireballRadius() <= 0.0F);
                  break;
               case LARGE:
                  spawnLargeExplosionParticles(level, context.getParticlePosition(), context.getFireballRadius() <= 0.0F);
                  break;
               case HUGE:
                  spawnHugeExplosionParticles(level, context.getParticlePosition(), context.getFireballRadius() <= 0.0F);
                  break;
               case GIANT:
                  spawnGiantExplosionParticles(level, context.getParticlePosition(), context.getFireballRadius() <= 0.0F);
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private final void playExplosionSoundLayers(
      ServerLevel level, Vec3 pos, SoundEvent close, float closeVolume, SoundEvent far, float farVolume, SoundEvent veryFar, float veryFarVolume, float gain
   ) {
      SpatialAudio.Cue cue = SpatialAudio.weaponCue(null, close, far, veryFar, closeVolume, farVolume, veryFarVolume);
      SpatialAudio.emit$default(level, pos, cue, gain, 1.0F, null, null, SpatialAudio.Category.EXPLOSION, null, 0.0, 512, null);
   }

   // $VF: synthetic method
   static void playExplosionSoundLayers$default(
      ParticleTool var0,
      ServerLevel var1,
      Vec3 var2,
      SoundEvent var3,
      float var4,
      SoundEvent var5,
      float var6,
      SoundEvent var7,
      float var8,
      float var9,
      int var10,
      Object var11
   ) {
      if ((var10 & 256) != 0) {
         var9 = 1.0F;
      }

      var0.playExplosionSoundLayers(var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   private final float explosionGain(ParticleTool.ParticleType type) {
      return switch (type) {
         case MINI -> 0.7F;
         case SMALL -> 1.0F;
         case MEDIUM -> 1.6F;
         case LARGE -> 2.4F;
         case HUGE -> 3.0F;
         case GIANT -> 3.6F;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @JvmStatic
   public static final void playExplosionSound(@Nullable Level level, @NotNull Vec3 pos, @NotNull ParticleTool.ParticleType type) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(type, "type");
      if (level instanceof ServerLevel) {
         switch (type) {
            case MINI:
               SpatialAudio.emit$default(
                  (ServerLevel)level,
                  pos,
                  new SpatialAudio.Cue(null, (SoundEvent)ModSounds.MINI_EXPLOSION.get(), null, null, 16.0F, 48.0F, 48.0F),
                  INSTANCE.explosionGain(type),
                  1.0F,
                  null,
                  null,
                  SpatialAudio.Category.EXPLOSION,
                  null,
                  0.0,
                  512,
                  null
               );
               break;
            case SMALL:
               ParticleTool var6 = INSTANCE;
               ServerLevel var10 = (ServerLevel)level;
               Object var18 = ModSounds.EXPLOSION_CLOSE.get();
               Intrinsics.checkNotNullExpressionValue(var18, "get(...)");
               var18 = (SoundEvent)var18;
               Object var27 = ModSounds.EXPLOSION_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var27, "get(...)");
               var27 = (SoundEvent)var27;
               Object var32 = ModSounds.EXPLOSION_VERY_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var32, "get(...)");
               var6.playExplosionSoundLayers(
                  var10, pos, (SoundEvent)var18, 2.0F, (SoundEvent)var27, 8.0F, (SoundEvent)var32, 32.0F, INSTANCE.explosionGain(type)
               );
               break;
            case MEDIUM:
               ParticleTool var5 = INSTANCE;
               ServerLevel var9 = (ServerLevel)level;
               Object var16 = ModSounds.EXPLOSION_CLOSE.get();
               Intrinsics.checkNotNullExpressionValue(var16, "get(...)");
               var16 = (SoundEvent)var16;
               Object var25 = ModSounds.EXPLOSION_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var25, "get(...)");
               var25 = (SoundEvent)var25;
               Object var31 = ModSounds.EXPLOSION_VERY_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var31, "get(...)");
               var5.playExplosionSoundLayers(
                  var9, pos, (SoundEvent)var16, 4.0F, (SoundEvent)var25, 16.0F, (SoundEvent)var31, 32.0F, INSTANCE.explosionGain(type)
               );
               break;
            case LARGE:
               ParticleTool var4 = INSTANCE;
               ServerLevel var8 = (ServerLevel)level;
               Object var14 = ModSounds.HUGE_EXPLOSION_CLOSE.get();
               Intrinsics.checkNotNullExpressionValue(var14, "get(...)");
               var14 = (SoundEvent)var14;
               Object var23 = ModSounds.HUGE_EXPLOSION_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var23, "get(...)");
               var23 = (SoundEvent)var23;
               Object var30 = ModSounds.HUGE_EXPLOSION_VERY_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var30, "get(...)");
               var4.playExplosionSoundLayers(
                  var8, pos, (SoundEvent)var14, 6.0F, (SoundEvent)var23, 20.0F, (SoundEvent)var30, 64.0F, INSTANCE.explosionGain(type)
               );
               break;
            case HUGE:
               ParticleTool var3 = INSTANCE;
               ServerLevel var7 = (ServerLevel)level;
               Object var12 = ModSounds.HUGE_EXPLOSION_CLOSE.get();
               Intrinsics.checkNotNullExpressionValue(var12, "get(...)");
               var12 = (SoundEvent)var12;
               Object var21 = ModSounds.HUGE_EXPLOSION_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var21, "get(...)");
               var21 = (SoundEvent)var21;
               Object var29 = ModSounds.HUGE_EXPLOSION_VERY_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var29, "get(...)");
               var3.playExplosionSoundLayers(
                  var7, pos, (SoundEvent)var12, 8.0F, (SoundEvent)var21, 24.0F, (SoundEvent)var29, 128.0F, INSTANCE.explosionGain(type)
               );
               break;
            case GIANT:
               ParticleTool var10000 = INSTANCE;
               ServerLevel var10001 = (ServerLevel)level;
               Object var10003 = ModSounds.HUGE_EXPLOSION_CLOSE.get();
               Intrinsics.checkNotNullExpressionValue(var10003, "get(...)");
               var10003 = (SoundEvent)var10003;
               Object var10005 = ModSounds.HUGE_EXPLOSION_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var10005, "get(...)");
               var10005 = (SoundEvent)var10005;
               Object var10007 = ModSounds.HUGE_EXPLOSION_VERY_FAR.get();
               Intrinsics.checkNotNullExpressionValue(var10007, "get(...)");
               var10000.playExplosionSoundLayers(
                  var10001, pos, (SoundEvent)var10003, 12.0F, (SoundEvent)var10005, 32.0F, (SoundEvent)var10007, 192.0F, INSTANCE.explosionGain(type)
               );
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnMiniExplosionParticles(@NotNull Level level, @NotNull Vec3 pos, boolean burst) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      double x = pos.x;
      double y = pos.y;
      double z = pos.z;
      if (level instanceof ServerLevel) {
         playExplosionSound(level, pos, ParticleTool.ParticleType.MINI);
         if (!burst) {
            return;
         }

         ServerLevel var10000 = (ServerLevel)level;
         SimpleParticleType var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
         sendParticle(var10000, (ParticleOptions)var10001, x, y, z, 2, 0.1, 0.1, 0.1, 0.02, true);
         INSTANCE.sendFireBurst((ServerLevel)level, x, y, z, 2, 0.05, 6.0F);
         var10000 = (ServerLevel)level;
         var10001 = ParticleTypes.LARGE_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
         sendParticle(var10000, (ParticleOptions)var10001, x, y, z, 1, 0.2, 0.2, 0.2, 0.02, true);
      }
   }

   // $VF: synthetic method
   public static void spawnMiniExplosionParticles$default(Level var0, Vec3 var1, boolean var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = true;
      }

      spawnMiniExplosionParticles(var0, var1, var2);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnSmallExplosionParticles(@Nullable Level level, @NotNull Vec3 pos, boolean burst) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      double x = pos.x;
      double y = pos.y;
      double z = pos.z;
      if (level instanceof ServerLevel) {
         playExplosionSound(level, pos, ParticleTool.ParticleType.SMALL);
         if (!burst) {
            return;
         }

         INSTANCE.sendFireBurst((ServerLevel)level, x, y, z, 3, 0.1, 8.0F);
         ServerLevel var10000 = (ServerLevel)level;
         SimpleParticleType var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
         sendParticle(var10000, (ParticleOptions)var10001, x, y, z, 3, 0.1, 0.1, 0.1, 0.02, true);
         var10000 = (ServerLevel)level;
         var10001 = ParticleTypes.LARGE_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
         sendParticle(var10000, (ParticleOptions)var10001, x, y, z, 4, 0.2, 0.2, 0.2, 0.02, true);
      }
   }

   // $VF: synthetic method
   public static void spawnSmallExplosionParticles$default(Level var0, Vec3 var1, boolean var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = true;
      }

      spawnSmallExplosionParticles(var0, var1, var2);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnMediumExplosionParticles(@Nullable Level level, @NotNull Vec3 pos, boolean burst) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      double x = pos.x;
      double y = pos.y;
      double z = pos.z;
      if (level instanceof ServerLevel) {
         if (!burst) {
            playExplosionSound(level, pos, ParticleTool.ParticleType.MEDIUM);
            return;
         }

         if (((ServerLevel)level).getBlockState(BlockPos.containing(x, y, z)).getBlock() == Blocks.WATER) {
            ServerLevel var10000 = (ServerLevel)level;
            SimpleParticleType var10001 = ParticleTypes.CLOUD;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
            sendParticle(var10000, (ParticleOptions)var10001, x, y + 3, z, 20, 1.0, 3.0, 1.0, 0.01, true);
            var10000 = (ServerLevel)level;
            var10001 = ParticleTypes.CLOUD;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
            sendParticle(var10000, (ParticleOptions)var10001, x, y + 3, z, 30, 2.0, 1.0, 2.0, 0.01, true);
            var10000 = (ServerLevel)level;
            var10001 = ParticleTypes.FALLING_WATER;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.FALLING_WATER, "FALLING_WATER");
            sendParticle(var10000, (ParticleOptions)var10001, x, y + 3, z, 50, 1.5, 4.0, 1.5, 1.0, true);
            var10000 = (ServerLevel)level;
            var10001 = ParticleTypes.BUBBLE_COLUMN_UP;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.BUBBLE_COLUMN_UP, "BUBBLE_COLUMN_UP");
            sendParticle(var10000, (ParticleOptions)var10001, x, y, z, 60, 3.0, 0.5, 3.0, 0.1, true);
         }

         playExplosionSound(level, pos, ParticleTool.ParticleType.MEDIUM);
         INSTANCE.sendFireBurst((ServerLevel)level, x, y + 0.5, z, 6, 0.6, 12.0F);
         ServerLevel var12 = (ServerLevel)level;
         SimpleParticleType var18 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
         sendParticle(var12, (ParticleOptions)var18, x, y + 1, z, 20, 0.2, 1.0, 0.2, 0.02, true);
         var12 = (ServerLevel)level;
         var18 = ParticleTypes.LARGE_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
         sendParticle(var12, (ParticleOptions)var18, x, y + 1, z, 10, 0.4, 1.0, 0.4, 0.02, true);
         var12 = (ServerLevel)level;
         var18 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
         sendParticle(var12, (ParticleOptions)var18, x, y + 0.25, z, 40, 2.0, 0.001, 2.0, 0.01, true);
      }
   }

   // $VF: synthetic method
   public static void spawnMediumExplosionParticles$default(Level var0, Vec3 var1, boolean var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = true;
      }

      spawnMediumExplosionParticles(var0, var1, var2);
   }

   private final void sendFireBurst(ServerLevel level, double x, double y, double z, int count, double spread, float size) {
      sendParticle(level, new CustomCloudOption(1.0F, 0.55F, 0.12F, 10, size, 0.0F, true, true), x, y, z, count, spread, spread, spread, 0.0, true);
      sendParticle(level, new CustomCloudOption(1.0F, 0.92F, 0.75F, 3, size * 1.6F, 0.0F, false, true), x, y, z, 1, 0.0, 0.0, 0.0, 0.0, true);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnLargeExplosionParticles(@Nullable Level level, @NotNull Vec3 pos, boolean burst) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      if (level instanceof ServerLevel) {
         if (burst) {
            ExplosionBurstMessage.Companion
               .send(
                  (ServerLevel)level,
                  ExplosionBurstMessage.Recipe.LARGE,
                  pos,
                  ((ServerLevel)level).getBlockState(BlockPos.containing((Position)pos)).getBlock() == Blocks.WATER
               );
         }

         playExplosionSound(level, pos, ParticleTool.ParticleType.LARGE);
      }
   }

   // $VF: synthetic method
   public static void spawnLargeExplosionParticles$default(Level var0, Vec3 var1, boolean var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = true;
      }

      spawnLargeExplosionParticles(var0, var1, var2);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnHugeExplosionParticles(@Nullable Level level, @NotNull Vec3 pos, boolean burst) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      double x = pos.x;
      double y = pos.y;
      double z = pos.z;
      if (level instanceof ServerLevel) {
         playExplosionSound(level, pos, ParticleTool.ParticleType.HUGE);
         if (burst) {
            ExplosionBurstMessage.Companion
               .send(
                  (ServerLevel)level,
                  ExplosionBurstMessage.Recipe.HUGE,
                  pos,
                  ((ServerLevel)level).getBlockState(BlockPos.containing((Position)pos)).getBlock() == Blocks.WATER
               );
         }

         ShakeClientMessage.Companion.sendToNearbyPlayers(level, x, y, z, 192.0, 30.0, 12.0);
      }
   }

   // $VF: synthetic method
   public static void spawnHugeExplosionParticles$default(Level var0, Vec3 var1, boolean var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = true;
      }

      spawnHugeExplosionParticles(var0, var1, var2);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnGiantExplosionParticles(@Nullable Level level, @NotNull Vec3 pos, boolean burst) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      double x = pos.x;
      double y = pos.y;
      double z = pos.z;
      if (level instanceof ServerLevel) {
         playExplosionSound(level, pos, ParticleTool.ParticleType.GIANT);
         if (burst) {
            ExplosionBurstMessage.Companion
               .send(
                  (ServerLevel)level,
                  ExplosionBurstMessage.Recipe.GIANT,
                  pos,
                  ((ServerLevel)level).getBlockState(BlockPos.containing((Position)pos)).getBlock() == Blocks.WATER
               );
         }

         ShakeClientMessage.Companion.sendToNearbyPlayers(level, x, y, z, 384.0, 30.0, 16.0);
      }
   }

   // $VF: synthetic method
   public static void spawnGiantExplosionParticles$default(Level var0, Vec3 var1, boolean var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = true;
      }

      spawnGiantExplosionParticles(var0, var1, var2);
   }

   @JvmStatic
   public static final void spawnBulletHitWaterParticles(@Nullable Level level, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      double x = pos.x;
      double y = pos.y;
      double z = pos.z;
      if (level instanceof ServerLevel) {
         INSTANCE.spawnRadialParticles((ServerLevel)level, new CustomCloudOption(1.0F, 1.0F, 1.0F, 20, 0.3F, 0.0F, false, false), pos, 60, 8.0);
         Mod.Companion.queueServerWork(8, () -> ParticleTool.spawnBulletHitWaterParticles$lambda$5(level, pos));
         Mod.Companion.queueServerWork(14, () -> ParticleTool.spawnBulletHitWaterParticles$lambda$6(level, pos));
         ServerLevel var10000 = (ServerLevel)level;
         SimpleParticleType var10001 = ParticleTypes.CLOUD;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
         sendParticle(var10000, (ParticleOptions)var10001, x, y - 0.2, z, 3, 0.2, 0.0, 0.2, 0.002, false);
         var10000 = (ServerLevel)level;
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.BUBBLE_COLUMN_UP, "BUBBLE_COLUMN_UP");
         sendParticle(var10000, (ParticleOptions)var10001, x, y - 0.5, z, 5, 0.4, 0.2, 0.4, 0.005, false);
      }
   }

   @JvmStatic
   public static final void cannonHitParticles(@NotNull ServerLevel serverLevel, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(serverLevel, "serverLevel");
      Intrinsics.checkNotNullParameter(pos, "pos");
      INSTANCE.sendFireBurst(serverLevel, pos.x, pos.y, pos.z, 2, 0.5, 8.0F);
   }

   @JvmStatic
   public static final void spawnMediumCannonMuzzleParticles(@NotNull Vec3 direct, @NotNull Vec3 pos, @NotNull ServerLevel serverLevel, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(direct, "direct");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(serverLevel, "serverLevel");
      spawnDirectionalParticles(4, 0.1, serverLevel, new CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 8, 0.7F, 1, 0.2F), direct, pos, 0.3);
      spawnDirectionalParticles(3, 0.06, serverLevel, new CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 8, 0.72F, 1, 0.15F), direct, pos, 0.2);
      spawnDirectionalParticles(1, 0.0, serverLevel, new CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 45, 0.88F, 2, 0.05F), direct, pos, 0.15);
      spawnDirectionalParticles(1, 0.0, serverLevel, new CannonMuzzleFlareOption(0.45F, 0.45F, 0.45F, 47, 0.9F, 2, 0.03F), direct, pos, 0.125);
      spawnDirectionalParticles(1, 0.0, serverLevel, new CannonMuzzleFlareOption(0.5F, 0.5F, 0.5F, 48, 0.92F, 2, 0.01F), direct, pos, 0.1);
   }

   @JvmStatic
   public static final void spawnBigCannonMuzzleParticles(@NotNull Vec3 direct, @NotNull Vec3 pos, @NotNull ServerLevel serverLevel, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(direct, "direct");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(serverLevel, "serverLevel");
      spawnDirectionalParticles(10, 0.1, serverLevel, new CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 8, 0.7F, 1, 2.2F), direct, pos, 1.0);
      spawnDirectionalParticles(8, 0.06, serverLevel, new CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 8, 0.72F, 1, 1.5F), direct, pos, 0.8);
      spawnDirectionalParticles(1, 0.0, serverLevel, new CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 36, 0.84F, 2, 1.1F), direct, pos, 0.6);
      spawnDirectionalParticles(1, 0.0, serverLevel, new CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 39, 0.87F, 2, 0.9F), direct, pos, 0.5);
      spawnDirectionalParticles(1, 0.0, serverLevel, new CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 42, 0.87F, 2, 0.7F), direct, pos, 0.35);
      spawnDirectionalParticles(1, 0.0, serverLevel, new CannonMuzzleFlareOption(0.4F, 0.4F, 0.4F, 45, 0.88F, 2, 0.5F), direct, pos, 0.25);
      spawnDirectionalParticles(1, 0.0, serverLevel, new CannonMuzzleFlareOption(0.45F, 0.45F, 0.45F, 47, 0.9F, 2, 0.3F), direct, pos, 0.17);
      spawnDirectionalParticles(1, 0.0, serverLevel, new CannonMuzzleFlareOption(0.5F, 0.5F, 0.5F, 48, 0.92F, 2, 0.1F), direct, pos, 0.1);
   }

   @JvmStatic
   public static final void spawnDirectionalParticles(
      int count, double radius, @NotNull ServerLevel level, @NotNull ParticleOptions particle, @NotNull Vec3 direct, @Nullable Vec3 pos, double speed
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(particle, "particle");
      Intrinsics.checkNotNullParameter(direct, "direct");
      if (pos != null) {
         Vec3 direction = direct.normalize();
         ParticleTool var10000 = INSTANCE;
         Intrinsics.checkNotNull(direction);
         Vec3 random = var10000.getRandomPerpendicular(direction);
         Vec3 u = random.normalize();
         Vec3 v = direction.cross(u).normalize();
         var10000 = INSTANCE;
         Intrinsics.checkNotNull(u);
         Intrinsics.checkNotNull(v);
         var10000.spawnCircularParticles(level, pos, u, v, count, radius, particle, direct, speed);
      }
   }

   @JvmStatic
   public static final void spawnDirectionalParticles(
      int count, double radius, @NotNull Level level, @NotNull ParticleOptions particle, @NotNull Vec3 direct, @Nullable Vec3 pos, double speed
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(particle, "particle");
      Intrinsics.checkNotNullParameter(direct, "direct");
      if (pos != null) {
         Vec3 direction = direct.normalize();
         ParticleTool var10000 = INSTANCE;
         Intrinsics.checkNotNull(direction);
         Vec3 random = var10000.getRandomPerpendicular(direction);
         Vec3 u = random.normalize();
         Vec3 v = direction.cross(u).normalize();
         var10000 = INSTANCE;
         Intrinsics.checkNotNull(u);
         Intrinsics.checkNotNull(v);
         var10000.spawnCircularParticles(level, pos, u, v, count, radius, particle, direct, speed);
      }
   }

   private final void spawnRadialParticles(ServerLevel level, ParticleOptions particle, Vec3 center, int count, double speed) {
      double phase = Math.random() * Math.PI * 2;

      for (int var9 = 0; var9 < count; var9++) {
         int $i$a$_repeat_ParticleTool$spawnRadialParticles$1 = 0;
         Vec3 direction = new Vec3(1.0, 0.0, 0.0).yRot((float)(phase + (Math.PI * 2) * var9 / count));
         sendParticle(level, particle, center.x, center.y, center.z, 0, direction.x, direction.y, direction.z, speed, true);
      }
   }

   private final Vec3 getRandomPerpendicular(Vec3 dir) {
      Vec3 candidate1 = new Vec3(dir.y, -dir.x, 0.0);
      return candidate1.lengthSqr() > 1.0E-4 ? candidate1 : new Vec3(0.0, dir.z, -dir.y);
   }

   private final void spawnCircularParticles(
      ServerLevel level, Vec3 center, Vec3 u, Vec3 v, int count, double radius, ParticleOptions particle, Vec3 direct, double speed
   ) {
      for (int i = 0; i < count; i++) {
         double theta = (Math.PI * 2) * i / count;
         double xOffset = radius * (Math.cos(theta) * u.x + Math.sin(theta) * v.x);
         double yOffset = radius * (Math.cos(theta) * u.y + Math.sin(theta) * v.y);
         double zOffset = radius * (Math.cos(theta) * u.z + Math.sin(theta) * v.z);
         Vec3 pos = center.add(xOffset, yOffset, zOffset);
         Intrinsics.checkNotNull(pos);
         this.spawnParticle(level, pos, particle, direct, center, speed);
      }
   }

   private final void spawnCircularParticles(
      Level level, Vec3 center, Vec3 u, Vec3 v, int count, double radius, ParticleOptions particle, Vec3 direct, double speed
   ) {
      for (int i = 0; i < count; i++) {
         double theta = (Math.PI * 2) * i / count;
         double xOffset = radius * (Math.cos(theta) * u.x + Math.sin(theta) * v.x);
         double yOffset = radius * (Math.cos(theta) * u.y + Math.sin(theta) * v.y);
         double zOffset = radius * (Math.cos(theta) * u.z + Math.sin(theta) * v.z);
         Vec3 pos = center.add(xOffset, yOffset, zOffset);
         Intrinsics.checkNotNull(pos);
         this.spawnParticle(level, pos, particle, direct, center, speed);
      }
   }

   private final void spawnParticle(ServerLevel level, Vec3 pos, ParticleOptions particle, Vec3 direct, Vec3 originPos, double speed) {
      Vec3 v0 = originPos.vectorTo(pos).normalize().add(direct.scale(6.0));
      sendParticle(level, particle, pos.x, pos.y, pos.z, 0, v0.x, v0.y, v0.z, speed, true);
   }

   private final void spawnParticle(Level level, Vec3 pos, ParticleOptions particle, Vec3 direct, Vec3 originPos, double speed) {
      Vec3 v0 = originPos.vectorTo(pos).normalize().add(direct.scale(6.0));
      sendParticle(level, particle, pos.x, pos.y, pos.z, v0.x, v0.y, v0.z, speed);
   }

   @JvmStatic
   public static final void sendParticle(
      @NotNull Level level, @NotNull ParticleOptions particle, double x, double y, double z, double xOffset, double yOffset, double zOffset, double speed
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(particle, "particle");
      Vec3 vec3 = new Vec3(xOffset, yOffset, zOffset).normalize().scale(speed * (0.75 + Math.random() * 0.5));
      level.addParticle(particle, x, y, z, vec3.x, vec3.y, vec3.z);
   }

   @JvmStatic
   public static final void spawnBarrelSmoke(int count, @NotNull ServerLevel level, @NotNull Vec3 v0, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(v0, "v0");
      Intrinsics.checkNotNullParameter(pos, "pos");

      for (int var4 = 0; var4 < count; var4++) {
         int $i$a$_repeat_ParticleTool$spawnBarrelSmoke$1 = 0;
         Object var10001 = ModParticleTypes.RISING_SMOKE.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         sendParticle(level, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 0, v0.x, v0.y, v0.z, 0.22, true);
      }
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnMiniExplosionParticles(@NotNull Level level, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      spawnMiniExplosionParticles$default(level, pos, false, 4, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnSmallExplosionParticles(@Nullable Level level, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      spawnSmallExplosionParticles$default(level, pos, false, 4, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnMediumExplosionParticles(@Nullable Level level, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      spawnMediumExplosionParticles$default(level, pos, false, 4, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnLargeExplosionParticles(@Nullable Level level, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      spawnLargeExplosionParticles$default(level, pos, false, 4, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnHugeExplosionParticles(@Nullable Level level, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      spawnHugeExplosionParticles$default(level, pos, false, 4, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void spawnGiantExplosionParticles(@Nullable Level level, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      spawnGiantExplosionParticles$default(level, pos, false, 4, null);
   }

   private static final Unit dispatchExplosionFx$lambda$3$lambda$2(Level $level, ExplosionFxContext $context) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($context, "$context");
      INSTANCE.dispatchExplosionFxToAudience($level, $context);
      return Unit.INSTANCE;
   }

   private static final Unit dispatchExplosionFx$lambda$3(Set $excluded, Level $level, ExplosionFxContext $context) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($context, "$context");
      VehicleDeathEffects.INSTANCE.withExclusions($excluded, () -> ParticleTool.dispatchExplosionFx$lambda$3$lambda$2(level, context));
      return Unit.INSTANCE;
   }

   private static final void spawnBulletHitWaterParticles$lambda$5(Level $level, Vec3 $pos) {
      Intrinsics.checkNotNullParameter($pos, "$pos");
      INSTANCE.spawnRadialParticles((ServerLevel)$level, new CustomCloudOption(1.0F, 1.0F, 1.0F, 17, 0.3F, 0.0F, false, false), $pos, 45, 8.0);
   }

   private static final void spawnBulletHitWaterParticles$lambda$6(Level $level, Vec3 $pos) {
      Intrinsics.checkNotNullParameter($pos, "$pos");
      INSTANCE.spawnRadialParticles((ServerLevel)$level, new CustomCloudOption(1.0F, 1.0F, 1.0F, 15, 0.3F, 0.0F, false, false), $pos, 30, 4.0);
   }

   @Serializable
      public static enum ParticleType {
      @SerializedName("Mini")
      @SerialName("Mini")
      MINI,
      @SerializedName("Small")
      @SerialName("Small")
      SMALL,
      @SerializedName("Medium")
      @SerialName("Medium")
      MEDIUM,
      @SerializedName("Large")
      @SerialName("Large")
      LARGE,
      @SerializedName("Huge")
      @SerialName("Huge")
      HUGE,
      @SerializedName("Giant")
      @SerialName("Giant")
      GIANT;

      @NotNull
      public static final ParticleTool.ParticleType.Companion Companion = new ParticleTool.ParticleType.Companion(null);
      @NotNull
      private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, () -> {
         Enum[] var10001 = values();
         String[] var0 = new String[]{"Mini", "Small", "Medium", "Large", "Huge", "Giant"};
         Annotation[][] var1 = new Annotation[][]{null, null, null, null, null, null};
         return EnumsKt.createAnnotatedEnumSerializer("com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType", var10001, var0, var1, null);
      });
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<ParticleTool.ParticleType> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final ParticleTool.ParticleType[] $values() {
         return new ParticleTool.ParticleType[]{MINI, SMALL, MEDIUM, LARGE, HUGE, GIANT};
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<ParticleTool.ParticleType> serializer() {
            return this.get$cachedSerializer();
         }

         // $VF: synthetic method
         private final KSerializer get$cachedSerializer() {
            return (KSerializer)ParticleTool.ParticleType.$cachedSerializer$delegate.getValue();
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[ParticleTool.ParticleType.values().length];

         try {
            var0[ParticleTool.ParticleType.MINI.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[ParticleTool.ParticleType.SMALL.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[ParticleTool.ParticleType.MEDIUM.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[ParticleTool.ParticleType.LARGE.ordinal()] = 4;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[ParticleTool.ParticleType.HUGE.ordinal()] = 5;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[ParticleTool.ParticleType.GIANT.ordinal()] = 6;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
