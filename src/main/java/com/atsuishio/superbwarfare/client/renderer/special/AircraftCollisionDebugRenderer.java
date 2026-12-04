package com.atsuishio.superbwarfare.client.renderer.special;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionPart;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionRole;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector3d;

public final class AircraftCollisionDebugRenderer {
   private AircraftCollisionDebugRenderer() {
   }

   public static void renderSegments(
      float[] segments, Matrix4d frame, Vec3 renderOrigin, PoseStack poses, VertexConsumer buffer, float red, float green, float blue
   ) {
      Pose pose = poses.last();
      Vector3d from = new Vector3d();
      Vector3d to = new Vector3d();

      for (int i = 0; i + 5 < segments.length; i += 6) {
         frame.transformPosition(segments[i], segments[i + 1], segments[i + 2], from);
         frame.transformPosition(segments[i + 3], segments[i + 4], segments[i + 5], to);
         double dx = to.x - from.x;
         double dy = to.y - from.y;
         double dz = to.z - from.z;
         double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
         if (length > 0.0) {
            float nx = (float)(dx / length);
            float ny = (float)(dy / length);
            float nz = (float)(dz / length);
            buffer.vertex(pose.pose(), (float)(from.x - renderOrigin.x), (float)(from.y - renderOrigin.y), (float)(from.z - renderOrigin.z))
               .color(red, green, blue, 1.0F)
               .normal(pose.normal(), nx, ny, nz)
               .endVertex();
            buffer.vertex(pose.pose(), (float)(to.x - renderOrigin.x), (float)(to.y - renderOrigin.y), (float)(to.z - renderOrigin.z))
               .color(red, green, blue, 1.0F)
               .normal(pose.normal(), nx, ny, nz)
               .endVertex();
         }
      }
   }

   public static void render(AircraftCollisionSnapshot snapshot, Vec3 renderOrigin, PoseStack poses, VertexConsumer buffer) {
      Pose pose = poses.last();

      for (AircraftCollisionPart part : snapshot.getParts()) {
         if (part.getActive()) {
            List<Vec3> vertices = part.getWorldVertices();
            float green = part.getRole() == AircraftCollisionRole.LANDING_GEAR ? 1.0F : 0.0F;
            float blue = part.getRole() == AircraftCollisionRole.FUSELAGE ? 1.0F : 0.0F;

            for (int corner = 0; corner < 8; corner++) {
               for (int axis = 1; axis <= 4; axis <<= 1) {
                  if ((corner & axis) == 0) {
                     Vec3 from = vertices.get(corner);
                     Vec3 to = vertices.get(corner | axis);
                     double dx = to.x - from.x;
                     double dy = to.y - from.y;
                     double dz = to.z - from.z;
                     double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
                     if (length > 0.0 && Double.isFinite(length)) {
                        float nx = (float)(dx / length);
                        float ny = (float)(dy / length);
                        float nz = (float)(dz / length);
                        buffer.vertex(pose.pose(), (float)(from.x - renderOrigin.x), (float)(from.y - renderOrigin.y), (float)(from.z - renderOrigin.z))
                           .color(0.0F, green, blue, 1.0F)
                           .normal(pose.normal(), nx, ny, nz)
                           .endVertex();
                        buffer.vertex(pose.pose(), (float)(to.x - renderOrigin.x), (float)(to.y - renderOrigin.y), (float)(to.z - renderOrigin.z))
                           .color(0.0F, green, blue, 1.0F)
                           .normal(pose.normal(), nx, ny, nz)
                           .endVertex();
                     }
                  }
               }
            }
         }
      }
   }
}
