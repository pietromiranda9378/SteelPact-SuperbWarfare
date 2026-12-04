package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.client.sound.spatial.DopplerSound;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialDoppler;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public abstract class VehicleFireSoundInstance extends AbstractTickableSoundInstance implements DopplerSound, VehicleAudioMix.Tagged {
   private final Minecraft client;
   private final Entity entity;
   private int fade = 0;
   private boolean die = false;

   public VehicleFireSoundInstance(SoundEvent sound, Minecraft client, Entity entity) {
      super(sound, SoundSource.AMBIENT, entity.getCommandSenderWorld().getRandom());
      this.client = client;
      this.entity = entity;
      this.looping = true;
      this.delay = 0;
   }

   @Override
   public VehicleAudioMix.Category vehicleMixCategory() {
      return VehicleAudioMix.weaponsOf(
         this.entity.getRootVehicle() instanceof VehicleEntity vehicle ? vehicle : (this.entity instanceof VehicleEntity self ? self : null)
      );
   }

   protected abstract boolean canPlay(Entity var1);

   protected abstract float getPitch(Entity var1);

   protected abstract float getVolume(Entity var1);

   public void tick() {
      LocalPlayer player = this.client.player;
      if (!this.entity.isRemoved() && player != null) {
         if (!this.canPlay(this.entity)) {
            this.die = true;
         }

         if (this.die) {
            if (this.fade > 0) {
               this.fade--;
            } else if (this.fade == 0) {
               this.stop();
               return;
            }
         } else if (this.fade < 3) {
            this.fade++;
         }

         this.volume = this.getVolume(this.entity) * this.fade;
         this.x = this.entity.getX();
         this.y = this.entity.getY();
         this.z = this.entity.getZ();
         this.pitch = this.getPitch(this.entity);
      } else {
         this.stop();
      }
   }

   @Override
   public Vec3 dopplerVelocity() {
      LocalPlayer player = this.client.player;
      return player != null && player.getRootVehicle() == this.entity ? null : SpatialDoppler.entityVelocity(this.entity);
   }

   public static class VehicleFireSound extends VehicleSoundInstance {
      public VehicleFireSound(VehicleEntity vehicle) {
         super(vehicle.getShootSoundInstance(), Minecraft.getInstance(), vehicle);
      }

      @Override
      public VehicleAudioMix.Category vehicleMixCategory() {
         return VehicleAudioMix.weaponsOf(this.mixVehicle());
      }

      @Override
      protected boolean canPlay(VehicleEntity vehicle) {
         return vehicle.isFiring();
      }

      @Override
      protected float getPitch(VehicleEntity vehicle) {
         return vehicle.shootingPitch();
      }

      @Override
      protected float getVolume(VehicleEntity vehicle) {
         return vehicle.shootingVolume();
      }
   }
}
