package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient;
import com.atsuishio.superbwarfare.client.sound.spatial.DopplerSound;
import com.atsuishio.superbwarfare.client.sound.spatial.RiddenSound;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialDoppler;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.init.ModSounds;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class FastProjectileSoundInstance extends AbstractTickableSoundInstance implements AttributedVehicleSound, DopplerSound, RiddenSound {
   private static final float MAX_VOLUME = 0.6F;
   private static final float MAX_RIDDEN_VOLUME = 0.35F;
   private final Minecraft client;
   private final FastThrowableProjectile entity;
   private int fade = 0;
   private boolean die = false;
   private Vec3 heardVelocity = null;

   @Override
   public UUID eliteSourceEntity() {
      return this.entity.getUUID();
   }

   public static float flightVolume(float wanted, int fade, boolean ridden) {
      return Math.min(wanted * fade, (ridden ? 0.35F : 0.6F) * fade / 3.0F);
   }

   public FastProjectileSoundInstance(SoundEvent sound, Minecraft client, FastThrowableProjectile entity) {
      super(sound, SoundSource.AMBIENT, entity.getCommandSenderWorld().getRandom());
      this.client = client;
      this.entity = entity;
      this.looping = true;
      this.delay = 0;
   }

   protected abstract boolean canPlay(FastThrowableProjectile var1);

   protected abstract float getPitch(FastThrowableProjectile var1);

   protected abstract float getVolume(FastThrowableProjectile var1);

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

         boolean ridden = this.listenerRides();
         this.volume = flightVolume(this.getVolume(this.entity), this.fade, ridden);
         this.relative = ridden;
         this.x = ridden ? 0.0 : this.entity.getX();
         this.y = ridden ? 0.0 : this.entity.getY();
         this.z = ridden ? 0.0 : this.entity.getZ();
         this.pitch = this.getPitch(this.entity);
         this.heardVelocity = SpatialDoppler.smoothed(this.heardVelocity, SpatialDoppler.entityVelocity(this.entity));
      } else {
         this.stop();
      }
   }

   @Override
   public boolean listenerRides() {
      return AircraftTvClient.viewedMunition() == this.entity;
   }

   @Override
   public Vec3 dopplerVelocity() {
      LocalPlayer player = this.client.player;
      return player != null && player.getRootVehicle() == this.entity ? null : this.heardVelocity;
   }

   @OnlyIn(Dist.CLIENT)
   public static class CoastSound extends FastProjectileSoundInstance {
      public CoastSound(FastThrowableProjectile entity) {
         super((SoundEvent)ModSounds.SHELL_FLY.get(), Minecraft.getInstance(), entity);
      }

      @Override
      protected boolean canPlay(FastThrowableProjectile entity) {
         return entity.isFastMoving() && !entity.isMotorBurning();
      }

      @Override
      protected float getPitch(FastThrowableProjectile entity) {
         double speed = entity.getDeltaMovement().length();
         return (float)Math.min(1.45, Math.max(0.85, 0.9 + speed * 0.08));
      }

      @Override
      protected float getVolume(FastThrowableProjectile entity) {
         return (float)Math.min(0.055 * entity.getDeltaMovement().length(), 0.35);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class FlySound extends FastProjectileSoundInstance {
      public FlySound(FastThrowableProjectile entity) {
         super(entity.getSound(), Minecraft.getInstance(), entity);
      }

      @Override
      protected boolean canPlay(FastThrowableProjectile entity) {
         return !entity.isMotorProjectile() ? entity.isFastMoving() : entity.isMotorBurning() && entity.isFastMoving();
      }

      @Override
      protected float getPitch(FastThrowableProjectile entity) {
         return 1.0F;
      }

      @Override
      protected float getVolume(FastThrowableProjectile entity) {
         return (float)Math.min(entity.getVolume() * 0.1 * entity.getDeltaMovement().length(), 1.5);
      }
   }
}
