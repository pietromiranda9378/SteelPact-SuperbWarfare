package com.atsuishio.superbwarfare.client.renderer;

import org.joml.Matrix4dc;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class FixedWingRiderPose {
   private FixedWingRiderPose() {
   }

   public static Vector3d translation(Matrix4dc bodyTransform, Vector3dc seat, Vector3dc riderOrigin) {
      return bodyTransform.isFinite() && seat.isFinite() && riderOrigin.isFinite()
         ? bodyTransform.transformPosition(seat, new Vector3d()).sub(riderOrigin)
         : new Vector3d();
   }

   public static Quaternionf rotation(Matrix4dc bodyTransform, float seatOrientation) {
      if (bodyTransform.isFinite() && Float.isFinite(seatOrientation)) {
         Quaternionf result = bodyTransform.getNormalizedRotation(new Quaternionf()).rotateY((float)Math.toRadians(180.0 - seatOrientation)).normalize();
         return Float.isFinite(result.x) && Float.isFinite(result.y) && Float.isFinite(result.z) && Float.isFinite(result.w) ? result : new Quaternionf();
      } else {
         return new Quaternionf();
      }
   }
}
