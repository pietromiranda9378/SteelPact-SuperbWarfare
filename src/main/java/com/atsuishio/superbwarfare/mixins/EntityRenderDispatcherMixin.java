package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
import com.atsuishio.superbwarfare.client.renderer.special.AircraftCollisionDebugRenderer;
import com.atsuishio.superbwarfare.client.renderer.special.OBBRenderer;
import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.tools.OBB;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
   @Inject(
      method = "render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void sbw$hideLocallyEndedRound(
      Entity entity, double x, double y, double z, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo callback
   ) {
      if (ClientProjectileTerrainImpacts.hidden(entity)) {
         callback.cancel();
      }
   }

   @Inject(
      method = "renderHitbox(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/entity/Entity;F)V",
      at = @At("RETURN")
   )
   private static void renderHitbox(PoseStack pMatrixStack, VertexConsumer pBuffer, Entity pEntity, float pPartialTicks, CallbackInfo ci) {
      if (!DebugFeaturePolicy.isReducedRosterPlaytest()) {
         if (pEntity instanceof VehicleEntity vehicle && !vehicle.enableAABB() && vehicle.getAircraftCollisionSnapshot(pPartialTicks) == null) {
            OBBRenderer.INSTANCE.render(vehicle, vehicle.getOBBs(), pMatrixStack, pBuffer, 0.0F, 1.0F, 0.0F, 1.0F, pPartialTicks);
         }
      }
   }

   @Inject(
      method = "renderHitbox(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/entity/Entity;F)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void onPreRenderHitbox(PoseStack pMatrixStack, VertexConsumer pBuffer, Entity pEntity, float pPartialTicks, CallbackInfo ci) {
      if (pEntity.getType().is(ModTags.EntityTypes.MINE) && (Boolean)MiscConfig.MINE_HITBOX_INVISIBLE.get()) {
         ci.cancel();
      } else if (!DebugFeaturePolicy.isReducedRosterPlaytest()) {
         if (pEntity instanceof VehicleEntity vehicle) {
            AircraftCollisionSnapshot snapshot = vehicle.getAircraftCollisionSnapshot(pPartialTicks);
            if (snapshot != null) {
               AircraftCollisionDebugRenderer.render(snapshot, vehicle.getLegacyInterpolatedPosition(pPartialTicks), pMatrixStack, pBuffer);
               Vec3 origin0 = vehicle.getLegacyInterpolatedPosition(pPartialTicks);
               if (AircraftDamageSections.segmented(vehicle)) {
                  Map<ResourceLocation, float[]> outline = vehicle.aircraftHitMeshOutline();
                  if (outline != null) {
                     Matrix4d frame = new Matrix4d(vehicle.getVehicleTransform(pPartialTicks));

                     for (Entry<ResourceLocation, float[]> section : outline.entrySet()) {
                        if (!AircraftDamageSections.gone(vehicle, section.getKey())) {
                           float[] rgb = AircraftDamageSections.debugColour(section.getKey());
                           AircraftCollisionDebugRenderer.renderSegments(section.getValue(), frame, origin0, pMatrixStack, pBuffer, rgb[0], rgb[1], rgb[2]);
                        }
                     }
                  }

                  for (AircraftDamageSections.DebugBox entry : AircraftDamageSections.debugBoxes(vehicle, pPartialTicks)) {
                     if (outline == null || entry.engine) {
                        Vector3d center = entry.box.center;
                        Vector3d half = entry.box.extents();
                        OBBRenderer.INSTANCE
                           .renderOBB(
                              pMatrixStack,
                              pBuffer,
                              center.x - origin0.x,
                              center.y - origin0.y,
                              center.z - origin0.z,
                              entry.box.rotation(),
                              half.x,
                              half.y,
                              half.z,
                              entry.red,
                              entry.green,
                              entry.blue,
                              1.0F
                           );
                     }
                  }

                  ci.cancel();
                  return;
               }

               OBBRenderer.INSTANCE.render(vehicle, vehicle.getOBBs(), pMatrixStack, pBuffer, 1.0F, 0.65F, 0.0F, 1.0F, pPartialTicks);
               Vec3 origin = vehicle.getLegacyInterpolatedPosition(pPartialTicks);

               for (OBB box : AircraftSurfaceModules.debugHitboxes(vehicle, pPartialTicks)) {
                  Vector3d center = box.center;
                  Vector3d half = box.extents();
                  OBBRenderer.INSTANCE
                     .renderOBB(
                        pMatrixStack,
                        pBuffer,
                        center.x - origin.x,
                        center.y - origin.y,
                        center.z - origin.z,
                        box.rotation(),
                        half.x,
                        half.y,
                        half.z,
                        1.0F,
                        0.25F,
                        0.25F,
                        1.0F
                     );
               }

               ci.cancel();
            }
         }
      }
   }
}
