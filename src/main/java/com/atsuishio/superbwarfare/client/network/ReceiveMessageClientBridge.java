package com.atsuishio.superbwarfare.client.network;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.MunitionFlightPlayback;
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.capability.ModCapabilities;
import com.atsuishio.superbwarfare.capability.living.PhosphorusFireCapability;
import com.atsuishio.superbwarfare.capability.player.PlayerVariable;
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
import com.atsuishio.superbwarfare.client.ContactEaseClient;
import com.atsuishio.superbwarfare.client.FarProjectilePlayback;
import com.atsuishio.superbwarfare.client.MunitionFlightClient;
import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen;
import com.atsuishio.superbwarfare.client.sound.AttributedVehicleSound;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.config.client.KillMessageConfig;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.event.KillMessageHandler;
import com.atsuishio.superbwarfare.inventory.menu.EnergyMenu;
import com.atsuishio.superbwarfare.network.message.receive.ClientMotionSyncMessage;
import com.atsuishio.superbwarfare.network.message.receive.ClientPhosphorusFireMessage;
import com.atsuishio.superbwarfare.network.message.receive.ClientSetMotionMessage;
import com.atsuishio.superbwarfare.network.message.receive.ClientVehicleItemMessage;
import com.atsuishio.superbwarfare.network.message.receive.ContainerDataMessage;
import com.atsuishio.superbwarfare.network.message.receive.FinishAssemblingVehicleMessage;
import com.atsuishio.superbwarfare.network.message.receive.LivingGunKillMessage;
import com.atsuishio.superbwarfare.network.message.receive.MunitionFlightMessage;
import com.atsuishio.superbwarfare.network.message.receive.PlayerVariablesSyncMessage;
import com.atsuishio.superbwarfare.network.message.receive.ProjectileContactWithdrawnMessage;
import com.atsuishio.superbwarfare.network.message.receive.ProjectileImpactPointMessage;
import com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage;
import com.atsuishio.superbwarfare.network.message.receive.SoundClientMessage;
import com.atsuishio.superbwarfare.network.message.receive.UnmatchedImpactPoints;
import com.atsuishio.superbwarfare.network.message.receive.VehicleBlastImpulseMessage;
import com.atsuishio.superbwarfare.tools.LivingKillRecord;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.Collection;
import java.util.Map.Entry;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ReceiveMessageClientBridge {
   private ReceiveMessageClientBridge() {
   }

   public static void handleSoundClient(SoundClientMessage msg) {
      LocalPlayer player = MinecraftUtil.getLocalPlayer();
      if (player == null) {
         return;
      }

      if ((msg.getSourceWeapon() == null || msg.getSourceWeapon().length() <= 128) && (msg.getChannel() == null || msg.getChannel().length() <= 96)) {
         if (!Intrinsics.areEqual(player.getUUID(), msg.getSender())
            || MinecraftUtil.getOptions().getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
            SoundEvent sound = SoundEvent.createVariableRangeEvent(msg.getLocation());
            double distance = player.position().distanceTo(new Vec3(msg.getX(), msg.getY(), msg.getZ()));
            int delay = (int)(distance / 17);
            if (delay > 0) {
               Mod.Companion.queueClientWork(delay, () -> playSound(msg, player, sound));
            } else {
               playSound(msg, player, sound);
            }
         }
      }
   }

   private static void playSound(SoundClientMessage msg, LocalPlayer player, SoundEvent sound) {
      if (Minecraft.getInstance().level != player.level()) {
         return;
      }

      if (msg.getSourceEntity() == null) {
         player.level().playSound((Player)player, msg.getX(), msg.getY(), msg.getZ(), sound, SoundSource.BLOCKS, msg.getRadius(), msg.getPitch());
      } else {
         SoundManager soundManager = Minecraft.getInstance().getSoundManager();
         soundManager.play((SoundInstance)(new AttributedSimpleSound(
            sound.getLocation(),
            SoundSource.BLOCKS,
            msg.getRadius(),
            msg.getPitch(),
            RandomSource.create(),
            false,
            0,
            Attenuation.LINEAR,
            msg.getX(),
            msg.getY(),
            msg.getZ()
         ) {
            @Override
            public UUID eliteSourceEntity() {
               return msg.getSourceEntity();
            }

            @Override
            public String eliteWeapon() {
               return msg.getSourceWeapon();
            }

            @Override
            public String eliteChannel() {
               String ch = msg.getChannel();
               return ch != null ? ch : "vehicle_sound";
            }
         }));
      }
   }

   public static void handleShakeClient(ShakeClientMessage msg) {
      LocalPlayer player = MinecraftUtil.getLocalPlayer();
      if (MinecraftUtil.isNullOrSpector((Player)player)) {
         return;
      }

      float strength = ((Number)DisplayConfig.EXPLOSION_SCREEN_SHAKE.get()).intValue() / 100.0F;
      if (strength <= 0.0F) {
         return;
      }

      double distance = player.position().distanceTo(new Vec3(msg.getX(), msg.getY(), msg.getZ()));
      int delay = (int)(distance / 17);
      if (delay > 0) {
         Mod.Companion.queueClientWork(delay, () -> applyShake(msg, player, strength));
      } else {
         applyShake(msg, player, strength);
      }
   }

   private static void applyShake(ShakeClientMessage msg, LocalPlayer player, float strength) {
      if (EliteDiagnostics.isClientEnabled()) {
         long gameTime = player.level().getGameTime();
         Object[] fields = new Object[]{
            "time", msg.getTime(),
            "radius", msg.getRadius(),
            "amplitude", msg.getAmplitude(),
            "scale", strength,
            "x", msg.getX(),
            "y", msg.getY(),
            "z", msg.getZ()
         };
         EliteDiagnostics.recordClient(gameTime, "fx.screen", "shake", fields);
      }

      ClientEventHandler.shakeTime = msg.getTime();
      ClientEventHandler.shakeRadius = msg.getRadius();
      ClientEventHandler.shakeAmplitude = msg.getAmplitude() * (float)(Math.PI / 180.0) * strength;
      ClientEventHandler.shakePos[0] = msg.getX();
      ClientEventHandler.shakePos[1] = msg.getY();
      ClientEventHandler.shakePos[2] = msg.getZ();
      ClientEventHandler.shakeType = 2 * (Math.random() - 0.5);
   }

   public static void handleClientMotionSync(ClientMotionSyncMessage msg) {
      ClientLevel level = MinecraftUtil.getClientLevel();
      if (level == null) {
         return;
      }

      Entity entity = level.getEntity(msg.getId());
      if (entity == null || ClientProjectileTerrainImpacts.ended(entity)) {
         return;
      }

      if (msg.getPositioned() && entity instanceof SmoothedBallisticProjectile smoothed && smoothed.smoothsBallisticFlight()) {
         double px = msg.getPx();
         double py = msg.getPy();
         double pz = msg.getPz();
         float vx = msg.getX();
         float vy = msg.getY();
         float vz = msg.getZ();
         if (!Double.isInfinite(px) && !Double.isNaN(px)
            && !Double.isInfinite(py) && !Double.isNaN(py)
            && !Double.isInfinite(pz) && !Double.isNaN(pz)
            && !Float.isInfinite(vx) && !Float.isNaN(vx)
            && !Float.isInfinite(vy) && !Float.isNaN(vy)
            && !Float.isInfinite(vz) && !Float.isNaN(vz)) {
            smoothed.acceptBallisticState(msg.getTick(), new Vec3(px, py, pz), new Vec3(vx, vy, vz));
            return;
         }
      }

      entity.lerpMotion(msg.getX(), msg.getY(), msg.getZ());
   }

   public static void handleClientPhosphorusFire(ClientPhosphorusFireMessage msg) {
      ClientLevel level = MinecraftUtil.getClientLevel();
      Entity entity = level != null ? level.getEntity(msg.getId()) : null;
      if (entity instanceof LivingEntity living) {
         PhosphorusFireCapability.Companion.of(living).setOnFire(msg.getFlag());
      }
   }

   public static void handleClientSetMotion(ClientSetMotionMessage msg) {
      LocalPlayer player = MinecraftUtil.getLocalPlayer();
      if (player != null) {
         player.setPos(VectorToolKt.toVec3(msg.getPosition()));
         player.setDeltaMovement(VectorToolKt.toVec3(msg.getMotion()));
      }
   }

   public static void handleClientVehicleItem(ClientVehicleItemMessage msg) {
      ClientLevel level = MinecraftUtil.getClientLevel();
      Entity entity = level != null ? level.getEntity(msg.getId()) : null;
      if (entity instanceof VehicleEntity vehicle) {
         Tag tag = msg.getTag();
         if (tag instanceof CompoundTag compound) {
            vehicle.getInventory().deserializeNBT(compound);
         }
      }
   }

   public static void handleContainerData(ContainerDataMessage msg) {
      LocalPlayer localPlayer = MinecraftUtil.getLocalPlayer();
      if (localPlayer != null && localPlayer.containerMenu.containerId == msg.getContainerId()) {
         for (ContainerDataMessage.Pair p : msg.getData()) {
            AbstractContainerMenu menu = localPlayer.containerMenu;
            Intrinsics.checkNotNull(menu, "null cannot be cast to non-null type com.atsuishio.superbwarfare.inventory.menu.EnergyMenu");
            ((EnergyMenu)menu).setData(p.getId(), p.getData());
         }
      }
   }

   public static void handleFinishAssemblingVehicle(FinishAssemblingVehicleMessage msg) {
      LocalPlayer player = MinecraftUtil.getLocalPlayer();
      if (player != null && player.containerMenu.containerId == msg.getContainerId()) {
         Screen screen = MinecraftUtil.getMc().screen;
         if (screen instanceof VehicleAssemblingScreen assemblingScreen) {
            assemblingScreen.finishAssembling();
         }
      }
   }

   public static void handleLivingGunKill(LivingGunKillMessage msg) {
      ClientLevel level = MinecraftUtil.getClientLevel();
      if (level == null) {
         return;
      }

      Entity attackerEntity = level.getEntity(msg.getAttackerId());
      if (!(attackerEntity instanceof LivingEntity entity)) {
         return;
      }

      if (!(entity instanceof Player || entity instanceof OwnableEntity ownable && ownable.getOwner() instanceof Player)) {
         return;
      }

      Entity target = level.getEntity(msg.getTargetId());
      if (target == null) {
         return;
      }

      Queue<LivingKillRecord> queue = KillMessageHandler.INSTANCE.getQUEUE();
      if (queue.size() >= ((Number)KillMessageConfig.KILL_MESSAGE_COUNT.get()).intValue()) {
         queue.poll();
      }

      ItemStack weapon = entity.getMainHandItem();
      Intrinsics.checkNotNullExpressionValue(weapon, "getMainHandItem(...)");
      queue.offer(new LivingKillRecord(entity, target, weapon, msg.getHeadshot(), msg.getDamageType()));
   }

   public static void handleMunitionFlight(MunitionFlightMessage msg) {
      ClientLevel level = MinecraftUtil.getClientLevel();
      Entity entity = level != null ? level.getEntity(msg.getId()) : null;
      if (entity instanceof FastThrowableProjectile projectile && !projectile.isRemoved() && projectile.interpolatesFlight()) {
         MunitionFlightClient.INSTANCE.accept(
            projectile,
            new MunitionFlightPlayback.Sample(
               msg.getStamp(),
               new Vec3(msg.getX(), msg.getY(), msg.getZ()),
               new Vec3(msg.getVx(), msg.getVy(), msg.getVz()),
               msg.getYRot(),
               msg.getXRot()
            )
         );
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static void handlePlayerVariablesSync(PlayerVariablesSyncMessage msg) {
      ClientLevel level = MinecraftUtil.getClientLevel();
      if (level == null) {
         return;
      }

      Entity entity = level.getEntity(msg.getTarget());
      if (entity == null) {
         return;
      }

      PlayerVariable variables = (PlayerVariable)entity.getCapability(ModCapabilities.PLAYER_VARIABLE, null).orElse(new PlayerVariable());
      Ammo[] types = ((Collection<Ammo>)PlayerVariablesSyncMessage.EntriesMappings.entries$0).toArray(new Ammo[0]);
      for (Entry entry : (Set<Entry>)(Set)msg.getData().entrySet()) {
         byte type = ((Number)entry.getKey()).byteValue();
         if (type == -1) {
            variables.setActiveThermalImaging(((Number)entry.getValue()).intValue() == 1);
         } else if (type >= 0 && type < types.length) {
            types[type].set(variables, ((Number)entry.getValue()).intValue());
         }
      }
   }

   public static void handleProjectileContactWithdrawn(ProjectileContactWithdrawnMessage msg) {
      int step = msg.getStep();
      if (step < 1 || step >= 40001) {
         throw new IllegalStateException("Invalid withdrawn contact step " + step + " for entity " + msg.getId());
      }

      ClientLevel level = MinecraftUtil.getClientLevel();
      Entity entity = level != null ? level.getEntity(msg.getId()) : null;
      if (entity == null || !ClientProjectileTerrainImpacts.ended(entity)) {
         if (entity instanceof SmoothedBallisticProjectile smoothed && smoothed.smoothsBallisticFlight()) {
            smoothed.withdrawPredictedContact(step);
         } else {
            String reason = entity != null ? entity.getType() + " (not a client-flown ballistic round)" : "no such entity";
            UnmatchedImpactPoints.INSTANCE.report(msg.getId(), reason);
         }
      }
   }

   public static void handleProjectileImpactPoint(ProjectileImpactPointMessage msg) {
      if (!msg.valid()) {
         throw new IllegalStateException(
            "Invalid projectile impact point for entity " + msg.getId() + ": (" + msg.getX() + ", " + msg.getY() + ", " + msg.getZ() + ") step " + msg.getStep()
         );
      }

      ClientLevel level = MinecraftUtil.getClientLevel();
      Entity entity = level != null ? level.getEntity(msg.getId()) : null;
      if (entity == null || !ClientProjectileTerrainImpacts.ended(entity)) {
         if (entity instanceof SmoothedBallisticProjectile smoothed && smoothed.smoothsBallisticFlight() && level != null) {
            if (msg.getFinal()) {
               ContactEaseClient.exactPointArrived((Level)level, entity, smoothed);
               FarProjectilePlayback.INSTANCE.finalImpactArrived(entity);
               smoothed.acceptImpactPoint(new Vec3(msg.getX(), msg.getY(), msg.getZ()), msg.getStep());
               ClientProjectileTerrainImpacts.INSTANCE.confirmedNative$superbwarfare(level, entity, msg.getStep());
            } else {
               ContactEaseClient.predictionArrived((Level)level, entity, smoothed, msg.getStep(), new Vec3(msg.getX(), msg.getY(), msg.getZ()));
               smoothed.acceptPredictedContact(msg.getStep(), new Vec3(msg.getX(), msg.getY(), msg.getZ()));
            }
         } else {
            String reason = entity != null ? entity.getType() + " (not a client-flown ballistic round)" : "no such entity";
            UnmatchedImpactPoints.INSTANCE.report(msg.getId(), reason);
         }
      }
   }

   public static void handleResetCameraType() {
      Options options = MinecraftUtil.getOptions();
      CameraType cameraType = ClientEventHandler.lastCameraType;
      if (cameraType == null) {
         cameraType = CameraType.FIRST_PERSON;
      }

      options.setCameraType(cameraType);
   }

   public static void handleVehicleBlastImpulse(VehicleBlastImpulseMessage msg) {
      if (!msg.valid()) {
         return;
      }

      ClientLevel level = MinecraftUtil.getClientLevel();
      Entity entity = level != null ? level.getEntity(msg.getEntityId()) : null;
      if (entity instanceof VehicleEntity vehicle && vehicle.isControlledByLocalInstance()) {
         vehicle.receiveBlastImpulse(msg.getVx(), msg.getVy(), msg.getVz(), msg.getYawSpin(), msg.getPitchSpin(), msg.getRollSpin());
      }
   }

   private static abstract class AttributedSimpleSound extends SimpleSoundInstance implements AttributedVehicleSound {
      AttributedSimpleSound(ResourceLocation loc, SoundSource src, float vol, float pitch, RandomSource rng, boolean loop, int delay, Attenuation att, double x, double y, double z) {
         super(loc, src, vol, pitch, rng, loop, delay, att, x, y, z, false);
      }
   }
}
