package com.atsuishio.superbwarfare.entity.vehicle.utils;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmokeDecoyEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.RangeTool;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public final class VehicleWeaponUtils {
   public static void adjustTurretAngle(VehicleEntity vehicle) {
      if (!vehicle.isWreck()) {
         Entity driver = vehicle.getNthEntity(vehicle.getTurretControllerIndex());
         Vec3 pos = vehicle.getBarrelPosition();
         if (driver != null && pos != null) {
            Vec3 aimPos = vehicle.getBoundingBox().getCenter().add(driver.getViewVector(1.0F).scale(512.0));
            Matrix4d transform = vehicle.getTurretTransform(1.0F);
            Vector4d worldPosition = VehicleVecUtils.transformPosition(transform, pos.x, pos.y, pos.z);
            Vec3 aimVec = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z).vectorTo(aimPos);
            turretAutoAimFromVector(vehicle, aimVec);
         }
      }
   }

   public static void turretAutoAimFromVector(VehicleEntity vehicle, Vec3 shootVec) {
      if (!vehicle.isWreck()) {
         if (shootVec != null && Double.isFinite(shootVec.x) && Double.isFinite(shootVec.y) && Double.isFinite(shootVec.z) && !(shootVec.lengthSqr() < 1.0E-12)
            )
          {
            float ySpeed = vehicle.getTurretTurnYSpeed();
            float xSpeed = vehicle.getTurretTurnXSpeed();
            Vec3 barrelVector = vehicle.getBarrelVector(1.0F);
            float diffY = (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(shootVec) + VehicleVecUtils.getYRotFromVector(barrelVector));
            float diffX = (float)Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(shootVec) + VehicleVecUtils.getXRotFromVector(barrelVector));
            if (Float.isFinite(diffX) && Float.isFinite(diffY)) {
               vehicle.turretTurnSound(diffX, diffY, 0.95F);
               if ((Boolean)vehicle.getEntityData().get(VehicleEntity.TURRET_DAMAGED)) {
                  ySpeed *= 0.2F;
                  xSpeed *= 0.2F;
               }

               float min = -ySpeed;
               vehicle.setTurretXRot(
                  Mth.clamp(vehicle.getTurretXRot() + Mth.clamp(1.0F * diffX, -xSpeed, xSpeed), -vehicle.getTurretMaxPitch(), -vehicle.getTurretMinPitch())
               );
               vehicle.setTurretYRot(
                  Mth.clamp(vehicle.getTurretYRot() - Mth.clamp(1.0F * diffY, min, ySpeed), -vehicle.getTurretMaxYaw(), -vehicle.getTurretMinYaw())
               );
               vehicle.setTurretYRotLock(Mth.clamp(-1.0F * diffY, min, ySpeed));
            }
         }
      }
   }

   public static void turretAutoAimFromUuid(VehicleEntity vehicle, String uuid, LivingEntity pLiving) {
      if (!vehicle.isWreck()) {
         Entity target = EntityFindUtil.findEntity(vehicle.level(), uuid);
         if (target != null) {
            if (target.getVehicle() != null) {
               target = target.getVehicle();
            }

            Vec3 targetPos = target.getBoundingBox().getCenter();
            Vec3 targetVel = target.getDeltaMovement();
            if (target instanceof LivingEntity living) {
               double gravity = living.getAttributeValue((Attribute)ForgeMod.ENTITY_GRAVITY.get());
               targetVel = targetVel.add(0.0, gravity, 0.0);
            }

            if (target instanceof Player) {
               targetVel = targetVel.multiply(2.0, 1.0, 2.0);
            }

            Vec3 targetVec = RangeTool.calculateFiringSolution(
               vehicle.getShootPos(pLiving, 1.0F)
                  .subtract(vehicle.getShootVec(pLiving, 1.0F).scale(vehicle.getShootPos(pLiving, 1.0F).distanceTo(pLiving.position()))),
               targetPos,
               targetVel,
               vehicle.getProjectileVelocity(pLiving),
               vehicle.getProjectileGravity(pLiving)
            );
            vehicle.turretAutoAimFromVector(targetVec);
         }
      }
   }

   public static void releaseSmokeDecoy(VehicleEntity vehicle, Vec3 vec3) {
      if (vehicle.decoyInputDown()) {
         if (vehicle.getDecoyReady() && vehicle.level() instanceof ServerLevel) {
            for (int i = 0; i < 8; i++) {
               SmokeDecoyEntity smokeDecoyEntity = new SmokeDecoyEntity(vehicle.level());
               smokeDecoyEntity.setPos(vehicle.getX(), vehicle.getY() + vehicle.getBbHeight(), vehicle.getZ());
               smokeDecoyEntity.decoyShoot(vehicle, vec3.yRot((-78.75F + 22.5F * i) * (float) (Math.PI / 180.0)), 4.0F, 8.0F);
               vehicle.level().addFreshEntity(smokeDecoyEntity);
            }

            vehicle.level().playSound(null, vehicle, (SoundEvent)ModSounds.DECOY_RELEASE.get(), vehicle.getSoundSource(), 1.0F, 1.0F);
            vehicle.setDecoyReloadCoolDown(500);
            vehicle.setDecoyReady(false);
         }

         vehicle.setDecoyInputDown(false);
      }

      if (!vehicle.getDecoyReady() && vehicle.getDecoyReloadCoolDown() == 0 && vehicle.level() instanceof ServerLevel) {
         vehicle.setDecoyReady(true);
         vehicle.level().playSound(null, vehicle, (SoundEvent)ModSounds.DECOY_RELOAD.get(), vehicle.getSoundSource(), 1.0F, 1.0F);
         vehicle.setDecoyReloadCoolDown(500);
      }
   }

   public static void releaseDecoy(VehicleEntity vehicle) {
      if (vehicle.decoyInputDown()) {
         if (vehicle.getDecoyReady() && vehicle.level() instanceof ServerLevel) {
            for (int i = 0; i < 54; i += 6) {
               int finalI = i;
               Mod.queueServerWork(i, () -> {
                  Matrix4d transform = vehicle.getVehicleTransform(1.0F);
                  Vector4d worldPositionO = VehicleVecUtils.transformPosition(transform, 0.0, 0.0, 0.0);
                  Vector4d worldPosition = VehicleVecUtils.transformPosition(transform, 1.0, -0.2, 0.6);
                  Vector4d worldPosition2 = VehicleVecUtils.transformPosition(transform, -1.0, -0.2, 0.6);
                  Vec3 shootVecO = new Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z);
                  Vec3 shootVec1 = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
                  Vec3 shootVec2 = new Vec3(worldPosition2.x, worldPosition2.y, worldPosition2.z);
                  shootDecoy(vehicle, shootVecO.vectorTo(shootVec1).normalize(), finalI == 6);
                  shootDecoy(vehicle, shootVecO.vectorTo(shootVec2).normalize(), finalI == 6);
               });
            }

            vehicle.setDecoyReloadCoolDown(400);
            vehicle.setDecoyReady(false);
         }

         vehicle.setDecoyInputDown(false);
      }

      if (!vehicle.getDecoyReady() && vehicle.getDecoyReloadCoolDown() == 0 && vehicle.level() instanceof ServerLevel) {
         vehicle.setDecoyReady(true);
         vehicle.level().playSound(null, vehicle, (SoundEvent)ModSounds.DECOY_RELOAD.get(), vehicle.getSoundSource(), 1.0F, 1.0F);
         vehicle.setDecoyReloadCoolDown(400);
      }
   }

   public static void shootDecoy(VehicleEntity vehicle, Vec3 shootVec, boolean first) {
      FlareDecoyEntity flareDecoyEntity = new FlareDecoyEntity(vehicle.level());
      flareDecoyEntity.setPos(
         vehicle.getX() + vehicle.getDeltaMovement().x, vehicle.getY() + 0.5 + vehicle.getDeltaMovement().y, vehicle.getZ() + vehicle.getDeltaMovement().z
      );
      flareDecoyEntity.decoyShoot(vehicle, shootVec, (float)(vehicle.getDeltaMovement().length() * 0.3F + 0.7), 8.0F);
      vehicle.level().addFreshEntity(flareDecoyEntity);
      vehicle.level()
         .playSound(
            null,
            vehicle,
            first ? (SoundEvent)ModSounds.DECOY_RELEASE_FIRST.get() : (SoundEvent)ModSounds.DECOY_RELEASE.get(),
            vehicle.getSoundSource(),
            2.0F,
            1.0F
         );
   }
}
