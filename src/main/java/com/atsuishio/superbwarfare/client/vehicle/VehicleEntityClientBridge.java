package com.atsuishio.superbwarfare.client.vehicle;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.client.VehicleAimPresentationController;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.camera.AircraftChaseCameraOffset;
import com.atsuishio.superbwarfare.client.camera.HelicopterWtCamera;
import com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Client-only helpers extracted from {@link VehicleEntity} so loading VehicleEntity
 * on a dedicated server never resolves client classes such as LocalPlayer, Minecraft, or CameraType.
 */
@OnlyIn(Dist.CLIENT)
public final class VehicleEntityClientBridge {
    private VehicleEntityClientBridge() {
    }

    public static void invalidateVehicleCamera(UUID vehicleUuid) {
        VehicleCameraResolver.INSTANCE.invalidateVehicle(vehicleUuid);
    }

    public static void invalidateControllerCamera(UUID controllerUuid) {
        VehicleCameraResolver.INSTANCE.invalidateController(controllerUuid);
    }

    public static Vec3 thirdPersonCameraPosition(VehicleType type, Vec3 authored) {
        Vec3 pos = AircraftChaseCameraOffset.INSTANCE.thirdPerson(type, authored);
        return new Vec3(pos.z + ClientMouseHandler.custom3pDistanceLerp, pos.y, pos.x);
    }

    public static boolean isAircraftSightActive(VehicleEntity vehicle) {
        return AircraftArmamentClient.isSightActive(vehicle);
    }

    public static boolean isHelicopterGunnerView(Entity controller, VehicleEntity vehicle) {
        return HelicopterWtCamera.gunnerView(controller instanceof Player ? (Player) controller : null, vehicle);
    }

    public static void clampZoomSightRotation(VehicleEntity vehicle, Entity entity, int seatIndex, boolean sightView) {
        if (entity != Minecraft.getInstance().player) {
            return;
        }
        if (!sightView && !ClientEventHandler.zoomVehicle) {
            return;
        }
        SeatInfo seat = (SeatInfo) CollectionsKt.getOrNull(vehicle.computed().seats(), seatIndex);
        if (seat == null) {
            return;
        }
        CameraPos camera = seat.getCameraPos();
        if (camera == null) {
            return;
        }
        Vec2 yawRange = camera.getZoomYawRange();
        Vec2 pitchRange = camera.getZoomPitchRange();
        if (yawRange == null && pitchRange == null) {
            return;
        }

        Vec3 forward = vehicle.getTransformDirectionFromString(1.0F, entity, "Vehicle");
        if (pitchRange != null && pitchRange.x <= pitchRange.y) {
            float relative = (float) Mth.wrapDegrees(entity.getXRot() - -VehicleVecUtils.getXRotFromVector(forward));
            float clamped = Mth.clamp(relative, -pitchRange.y, -pitchRange.x);
            entity.xRotO += clamped - relative;
            entity.setXRot(entity.getXRot() + clamped - relative);
        }

        if (yawRange != null && yawRange.x <= yawRange.y) {
            float relative = (float) Mth.wrapDegrees(entity.getYRot() - -VehicleVecUtils.getYRotFromVector(forward));
            float clamped = Mth.clamp(relative, yawRange.x, yawRange.y);
            entity.yRotO += clamped - relative;
            entity.setYRot(entity.getYRot() + clamped - relative);
        }
    }

    public static boolean isFirstPersonCamera() {
        return Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON;
    }

    public static Vec3 cameraDirection() {
        return new Vec3(Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector());
    }

    public static double freeCameraPitch() {
        return ClientMouseHandler.freeCameraPitch;
    }

    public static boolean isLocallyOwnedAimPresentation(VehicleEntity vehicle, VehicleAimChannel channel, int seatIndex) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        if (player.level() == vehicle.level() && player.getVehicle() == vehicle) {
            int localSeat = vehicle.getSeatIndex(player);
            return localSeat == seatIndex
                || (channel == VehicleAimChannel.TURRET
                    && vehicle.hasPassengerWeaponStation()
                    && localSeat == vehicle.getPassengerWeaponStationControllerIndex()
                    && seatIndex == vehicle.getTurretControllerIndex());
        }
        return false;
    }

    public static float frameTime() {
        return RangesKt.coerceIn(Minecraft.getInstance().getFrameTime(), 0.0F, 1.0F);
    }

    public static boolean isPredictingAim(VehicleEntity vehicle, VehicleAimChannel channel) {
        return VehicleAimPresentationController.isPredicting(vehicle, channel);
    }
}
