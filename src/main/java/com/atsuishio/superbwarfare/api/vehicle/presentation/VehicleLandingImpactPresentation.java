package com.atsuishio.superbwarfare.api.vehicle.presentation;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelTouchdown;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.google.common.collect.UnmodifiableIterator;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class VehicleLandingImpactPresentation {
   @NotNull
   public static final VehicleLandingImpactPresentation INSTANCE = new VehicleLandingImpactPresentation();
   public static final double IMPULSE_PHASE = 1.0;
   public static final double OCCUPANT_RADIUS = 32.0;
   public static final double MAX_PEAK_DEGREES = 0.65;
   private static final double DEGREES_PER_BLOCK_PER_TICK = 2.0;
   private static final double EXISTING_MOUNTED_ATTENUATION = 0.1;
   public static final double MAX_WHEEL_PEAK_DEGREES = 3.0;
   public static final double MIN_WHEEL_PEAK_DEGREES = 2.0;
   public static final int MAX_SMOKE_PER_CONTACT_GROUP = 32;

   private VehicleLandingImpactPresentation() {
   }

   public final double amplitude$superbwarfare(double impactSpeedBlocksPerTick) {
      if (!Double.isInfinite(impactSpeedBlocksPerTick) && !Double.isNaN(impactSpeedBlocksPerTick) && !(impactSpeedBlocksPerTick <= 0.0)) {
         double peak = RangesKt.coerceAtMost(impactSpeedBlocksPerTick * 2.0, 0.65);
         return peak / 0.0017453292F;
      } else {
         return 0.0;
      }
   }

   @JvmStatic
   public static final void onGearImpact(@NotNull VehicleEntity vehicle, double impactSpeedBlocksPerTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide && !vehicle.isRemoved() && !vehicle.isWreck()) {
         if (vehicle.getVehicleType() == VehicleType.AIRPLANE || vehicle.getVehicleType() == VehicleType.HELICOPTER) {
            double amplitude = INSTANCE.amplitude$superbwarfare(impactSpeedBlocksPerTick);
            if (!(amplitude <= 0.0)) {
               INSTANCE.shakeOccupants(vehicle, amplitude);
            }
         }
      }
   }

   public final double wheelAmplitude$superbwarfare(@NotNull AircraftWheelContactGroup group, double sinkSpeedBlocksPerTick) {
      Intrinsics.checkNotNullParameter(group, "group");
      if (!Double.isInfinite(sinkSpeedBlocksPerTick) && !Double.isNaN(sinkSpeedBlocksPerTick) && !(sinkSpeedBlocksPerTick <= 0.0)) {
         double groupScale = switch (group) {
            case MAIN -> 1.0;
            case NOSE -> 0.6;
            case TAIL -> 0.5;
            default -> throw new NoWhenBranchMatchedException();
         };
         double peak = RangesKt.coerceAtMost(2.0 + sinkSpeedBlocksPerTick * 5.0, 3.0) * groupScale;
         return peak / 0.0017453292F;
      } else {
         return 0.0;
      }
   }

   public final int wheelSmokeCount$superbwarfare(int contacts, double sinkSpeedBlocksPerTick) {
      if ((1 <= contacts ? contacts < 33 : false)
         && !Double.isInfinite(sinkSpeedBlocksPerTick)
         && !Double.isNaN(sinkSpeedBlocksPerTick)
         && !(sinkSpeedBlocksPerTick <= 0.0)) {
         int perContact = 12 + (int)(RangesKt.coerceAtMost(sinkSpeedBlocksPerTick, 1.0) * 8.0);
         return RangesKt.coerceAtMost(contacts * perContact, 32);
      } else {
         return 0;
      }
   }

   public final float tireVolume$superbwarfare(double horizontalSpeedBlocksPerTick) {
      return !Double.isInfinite(horizontalSpeedBlocksPerTick) && !Double.isNaN(horizontalSpeedBlocksPerTick) && !(horizontalSpeedBlocksPerTick < 0.25)
         ? (float)RangesKt.coerceAtMost(0.2 + (horizontalSpeedBlocksPerTick - 0.25) * 0.35, 0.95)
         : 0.0F;
   }

   @JvmStatic
   public static final void onWheelTouchdown(@NotNull VehicleEntity vehicle, @NotNull AircraftWheelTouchdown event) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(event, "event");
      Level var4 = vehicle.level();
      ServerLevel var10000 = var4 instanceof ServerLevel ? (ServerLevel)var4 : null;
      if ((var4 instanceof ServerLevel ? (ServerLevel)var4 : null) != null) {
         ServerLevel level = var10000;
         if (!vehicle.isRemoved() && !vehicle.isWreck() && vehicle.getVehicleType() == VehicleType.AIRPLANE) {
            double amplitude = INSTANCE.wheelAmplitude$superbwarfare(event.getGroup(), event.getSinkSpeedBlocksPerTick());
            if (!(amplitude <= 0.0)) {
               INSTANCE.shakeOccupants(vehicle, amplitude);
               float volume = INSTANCE.tireVolume$superbwarfare(vehicle.getDeltaMovement().horizontalDistance());
               if (volume > 0.0F) {
                  Iterable remainder = event.getContacts();
                  double index = 0.0;

                  for (Object point : remainder) {
                     Vec3 it = (Vec3)point;
                     int $i$a$_sumOfDouble_VehicleLandingImpactPresentation$onWheelTouchdown$x$1 = 0;
                     double var21 = it.x;
                     index += var21;
                  }

                  double x = index / event.getContacts().size();
                  Iterable _contactsY = event.getContacts();
                  double var29 = 0.0;

                  for (Object var36 : _contactsY) {
                     Vec3 it = (Vec3)var36;
                     int $i$a$_sumOfDouble_VehicleLandingImpactPresentation$onWheelTouchdown$y$1 = 0;
                     double var39 = it.y;
                     var29 += var39;
                  }

                  double y = var29 / event.getContacts().size();
                  Iterable var31 = event.getContacts();
                  double var35 = 0.0;

                  for (Object var38 : var31) {
                     Vec3 it = (Vec3)var38;
                     int $i$a$_sumOfDouble_VehicleLandingImpactPresentation$onWheelTouchdown$z$1 = 0;
                     double var40 = it.z;
                     var35 += var40;
                  }

                  double z = var35 / event.getContacts().size();

                  float pitch = switch (event.getGroup()) {
                     case MAIN -> 0.95F;
                     case NOSE -> 1.1F;
                     case TAIL -> 1.16F;
                     default -> throw new NoWhenBranchMatchedException();
                  };
                  level.playSound(null, x, y, z, (SoundEvent)ModSounds.AIRCRAFT_TIRE_TOUCHDOWN.get(), SoundSource.NEUTRAL, volume, pitch);
               }

               int total = INSTANCE.wheelSmokeCount$superbwarfare(event.getContacts().size(), event.getSinkSpeedBlocksPerTick());
               int each = total / event.getContacts().size();
               int remainder = total % event.getContacts().size();
               int index = 0;

               for (int var28 = event.getContacts().size(); index < var28; index++) {
                  int count = each + (index < remainder ? 1 : 0);
                  if (count != 0) {
                     Vec3 point = event.getContacts().get(index);
                     level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, point.x, point.y, point.z, count, 0.12, 0.05, 0.12, 0.025);
                  }
               }
            }
         }
      }
   }

   private final void shakeOccupants(VehicleEntity vehicle, double amplitude) {
      UnmodifiableIterator var10000 = vehicle.passengers.iterator();
      Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
      UnmodifiableIterator var4 = var10000;

      while (var4.hasNext()) {
         Entity occupant = (Entity)var4.next();
         if (occupant instanceof ServerPlayer
            && ((ServerPlayer)occupant).isAlive()
            && !((ServerPlayer)occupant).isSpectator()
            && ((ServerPlayer)occupant).getVehicle() == vehicle
            && ((ServerPlayer)occupant).level() == vehicle.level()
            && !VehicleScreenEffects.shields(occupant)) {
            MinecraftUtil.sendPacket(
               (Player)occupant,
               new ShakeClientMessage(1.0, 32.0, amplitude, ((ServerPlayer)occupant).getX(), ((ServerPlayer)occupant).getY(), ((ServerPlayer)occupant).getZ())
            );
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[AircraftWheelContactGroup.values().length];

         try {
            var0[AircraftWheelContactGroup.MAIN.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[AircraftWheelContactGroup.NOSE.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[AircraftWheelContactGroup.TAIL.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
