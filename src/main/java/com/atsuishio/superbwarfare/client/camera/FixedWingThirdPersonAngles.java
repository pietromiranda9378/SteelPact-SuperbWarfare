package com.atsuishio.superbwarfare.client.camera;

import org.joml.Matrix4d;

public final class FixedWingThirdPersonAngles {
   private boolean initialized;
   private float yaw;
   private float pitch;

   public boolean update(float canonicalYaw, float canonicalPitch) {
      if (!Float.isFinite(canonicalYaw) || !Float.isFinite(canonicalPitch)) {
         this.initialized = false;
         return false;
      } else if (!this.initialized) {
         this.yaw = canonicalYaw;
         this.pitch = canonicalPitch;
         this.initialized = true;
         return true;
      } else {
         double yawA = nearest(canonicalYaw, this.yaw);
         double pitchA = nearest(canonicalPitch, this.pitch);
         double yawB = nearest(canonicalYaw + 180.0, this.yaw);
         double pitchB = nearest(180.0 - canonicalPitch, this.pitch);
         double distanceA = squared(yawA - this.yaw) + squared(pitchA - this.pitch);
         double distanceB = squared(yawB - this.yaw) + squared(pitchB - this.pitch);
         this.yaw = (float)Math.IEEEremainder(distanceB < distanceA ? yawB : yawA, 360.0);
         this.pitch = (float)Math.IEEEremainder(distanceB < distanceA ? pitchB : pitchA, 360.0);
         return true;
      }
   }

   public float yaw() {
      return this.yaw;
   }

   public float pitch() {
      return this.pitch;
   }

   public FixedWingThirdPersonAngles presentation(boolean freeCameraHeld) {
      return this.initialized && !freeCameraHeld ? this : null;
   }

   public void applyOrbitRotation(Matrix4d transform, double freeYaw, double freePitch) {
      transform.setRotationYXZ(Math.toRadians(-this.yaw + freeYaw), Math.toRadians(this.pitch + freePitch), 0.0);
   }

   private static double nearest(double value, double reference) {
      return reference + Math.IEEEremainder(value - reference, 360.0);
   }

   private static double squared(double value) {
      return value * value;
   }
}
