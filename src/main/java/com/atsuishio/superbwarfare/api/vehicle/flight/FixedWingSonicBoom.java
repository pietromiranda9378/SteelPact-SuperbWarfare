package com.atsuishio.superbwarfare.api.vehicle.flight;

import com.atsuishio.superbwarfare.compat.SoundBarrierCompat;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.SonicBoomMessage;
import com.atsuishio.superbwarfare.network.message.receive.SonicParticleBurst;
import com.atsuishio.superbwarfare.network.message.receive.SoundClientMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SoundTool;
import java.util.List;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public final class FixedWingSonicBoom {
   @NotNull
   public static final FixedWingSonicBoom INSTANCE = new FixedWingSonicBoom();

   private FixedWingSonicBoom() {
   }

   public final void emit(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Level nativeBursts = vehicle.level();
      ServerLevel var10000 = nativeBursts instanceof ServerLevel ? (ServerLevel)nativeBursts : null;
      if ((nativeBursts instanceof ServerLevel ? (ServerLevel)nativeBursts : null) != null) {
         ServerLevel level = var10000;
         Vec3 center = vehicle.position().add(0.0, vehicle.getBbHeight() * 0.5, 0.0);
         List nativeBurstsx = SoundBarrierCompat.INSTANCE.particles(vehicle);
         Entity var26 = vehicle;
         Object[] message = new Object[8];
         message[0] = "provider";
         message[1] = nativeBurstsx.isEmpty() ? "sbw_fallback" : "supersonic";
         message[2] = "bursts";
         message[3] = nativeBurstsx.size();
         message[4] = "particles";
         Iterable var6 = nativeBurstsx;
         byte var16 = 5;
         String var14 = "SONIC_EFFECT";
         String var13 = "fixed_wing";
         Entity var12 = var26;
         int player = 0;

         for (Object var9 : var6) {
            SonicParticleBurst variant = (SonicParticleBurst)var9;
            int $i$a$-sumOfInt-FixedWingSonicBoom$emit$1 = 0;
            int var18 = Math.max(1, variant.getCount());
            player += var18;
         }

         message[var16] = player;
         message[6] = "threshold_kmh";
         message[7] = 400.0;
         EliteDiagnostics.record(var12, var13, var14, message);
         if (nativeBurstsx.isEmpty()) {
            Object var10001 = ModSounds.SONIC_BOOM.get();
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            var10001 = (SoundEvent)var10001;
            Intrinsics.checkNotNull(center);
            SoundTool.playDistantSound(level, (SoundEvent)var10001, center, 128.0F, 0.85F, null, vehicle, null, "SONIC_BOOM");
         }

         Intrinsics.checkNotNull(center);
         Vec3 var10003 = Vec3.directionFromRotation(vehicle.getXRot(), vehicle.getYRot());
         Intrinsics.checkNotNullExpressionValue(var10003, "directionFromRotation(...)");
         SonicBoomMessage messagex = new SonicBoomMessage(center, var10003, RangesKt.coerceIn(vehicle.getBbWidth() * 0.65F, 1.5F, 8.0F), nativeBurstsx);

         for (ServerPlayer playerx : level.players()) {
            if (playerx.distanceToSqr(center) <= 4194304.0) {
               Intrinsics.checkNotNull(playerx);
               MinecraftUtil.sendPacketTo((Player)playerx, messagex);
               if (!nativeBurstsx.isEmpty()) {
                  double distance = playerx.distanceToSqr(center);
                  String variant = distance < 40000.0 ? "close" : (distance <= 490000.0 ? "medium" : "far");
                  SoundEvent var27 = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("supersonic", "sonic_boom_" + variant));
                  if (var27 == null) {
                     var10000 = (ServerLevel)ModSounds.SONIC_BOOM.get();
                     Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                     var27 = (SoundEvent)var10000;
                  }

                  SoundEvent sound = var27;
                  Player var29 = (Player)playerx;
                  ResourceLocation var31 = sound.getLocation();
                  Intrinsics.checkNotNullExpressionValue(var31, "getLocation(...)");
                  double var10004 = center.x;
                  double var10005 = center.y;
                  double var10006 = center.z;
                  UUID var10009 = UUID.randomUUID();
                  Intrinsics.checkNotNullExpressionValue(var10009, "randomUUID(...)");
                  MinecraftUtil.sendPacketTo(
                     var29, new SoundClientMessage(var31, var10004, var10005, var10006, 128.0F, 1.0F, var10009, vehicle.getUUID(), null, "SONIC_BOOM")
                  );
               }
            }
         }
      }
   }
}
