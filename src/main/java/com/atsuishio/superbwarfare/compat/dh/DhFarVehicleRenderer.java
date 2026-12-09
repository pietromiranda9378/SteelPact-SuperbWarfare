package com.atsuishio.superbwarfare.compat.dh;

import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleDiagnostics;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore;
import com.atsuishio.superbwarfare.client.FarVehicleClient;
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DhFarVehicleRenderer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DhFarVehicleRenderer.class);
    private static final int FAR_SKY_LIGHT = LightTexture.pack(0, 15);

    private static volatile Set<Integer> rendered = Collections.emptySet();
    private static boolean earlyDepthReversed = false;
    private static boolean earlyDepthValid = false;
    private static boolean loggedFirst = false;

    private static Method dhNearClipMethod;
    private static boolean dhNearClipLookedUp = false;

    private DhFarVehicleRenderer() {}

    public static boolean isAvailable() {
        return ModList.get().isLoaded("distanthorizons") && Boolean.TRUE.equals(FarVehicleRenderConfig.ENABLED.get());
    }

    public static Set<Integer> renderedLastFrame() {
        return rendered;
    }

    public static boolean isRenderedInDh(Entity entity) {
        return entity != null && rendered.contains(entity.getId());
    }

    public static void clearRendered() {
        rendered = Collections.emptySet();
    }

    public static double dhFadeStartDistance() {
        float near = -1.0F;
        if (!dhNearClipLookedUp) {
            dhNearClipLookedUp = true;
            try {
                Class<?> c = Class.forName("com.seibel.distanthorizons.core.util.RenderUtil", false, DhFarVehicleRenderer.class.getClassLoader());
                dhNearClipMethod = c.getMethod("getNearClipPlaneInBlocks");
            } catch (Throwable ignored) {
                dhNearClipMethod = null;
            }
        }
        if (dhNearClipMethod != null) {
            try {
                Object res = dhNearClipMethod.invoke(null);
                if (res instanceof Number n) near = n.floatValue();
            } catch (Throwable e) {
                dhNearClipMethod = null;
            }
        }
        if (!(near > 0.0F)) {
            double chunks = Minecraft.getInstance().options.getEffectiveRenderDistance();
            near = (float) Math.max(16.0, (chunks - 1.0) * 16.0);
        }
        return (near + 16.0) * 1.5;
    }

    private static boolean insideLoadedTerrain(ClientLevel level, double x, double y, double z, Vec3 cam) {
        int cx = Mth.floor(x) >> 4;
        int cz = Mth.floor(z) >> 4;
        if (!level.getChunkSource().hasChunk(cx, cz)) return false;
        double range = Math.max(0, Minecraft.getInstance().options.getEffectiveRenderDistance() - 1) * 16.0;
        double dx = x - cam.x;
        double dz = z - cam.z;
        if (dx * dx + dz * dz > range * range) return false;
        return level.isLoaded(BlockPos.containing(x, y + 1.0, z))
                && level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z)) != null;
    }

    public static void render(boolean latePass) {
        if (!isAvailable()) {
            rendered = Collections.emptySet();
            return;
        }
        DhDepthTexture.init();

        float[] m = DhDepthHook.mvmProj;
        if (m == null || m.length < 16) return;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || FarVehicleClient.INSTANCE.currentLevel() != level) {
            if (!latePass) rendered = Collections.emptySet();
            return;
        }

        Collection<FarVehicleStore.Entry> entries = FarVehicleClient.INSTANCE.getStore().values();
        if (entries.isEmpty()) {
            if (!latePass) rendered = Collections.emptySet();
            return;
        }

        boolean split = DhApplyShaderLateHook.isRegistered();
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 cam = camera.getPosition();
        float partialTick = mc.getFrameTime();
        double fadeDistSq = dhFadeStartDistance();
        fadeDistSq *= fadeDistSq;
        double minDhDist = Math.max(128.0, dhFadeStartDistance() * 0.85);
        double minDhDistSq = minDhDist * minDhDist;
        double vanillaDist = Math.max(32.0, mc.options.getEffectiveRenderDistance() * 16.0);
        double vanillaDistSq = vanillaDist * vanillaDist;
        Entity playerVehicle = mc.player != null ? mc.player.getRootVehicle() : null;

        List<VehicleEntity> todo = new ArrayList<>();
        for (FarVehicleStore.Entry entry : entries) {
            VehicleEntity vehicle;
            try {
                vehicle = FarVehicleClient.INSTANCE.resolve(entry, partialTick);
            } catch (RuntimeException ex) {
                FarVehicleClient.INSTANCE.renderFailed(entry.getCurrent().getType());
                continue;
            }
            if (vehicle == null || vehicle.isRemoved() || vehicle.isInvisible()) continue;
            if (playerVehicle != null && (vehicle == playerVehicle || vehicle.getId() == playerVehicle.getId())) continue;

            Vec3 pos = vehicle.getLegacyInterpolatedPosition(partialTick);
            double distSq = pos.distanceToSqr(cam);
            if (distSq < minDhDistSq) continue;

            boolean faded = distSq >= fadeDistSq;
            boolean nearby = insideLoadedTerrain(level, pos.x, pos.y, pos.z, cam);
            if (!faded && nearby) continue;

            boolean inVanilla = distSq < vanillaDistSq;
            if (split && inVanilla != latePass) continue;

            todo.add(vehicle);
        }

        if (todo.isEmpty()) {
            if (!latePass) rendered = Collections.emptySet();
            return;
        }

        Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting previousSorting = RenderSystem.getVertexSorting();
        PoseStack modelViewStack = RenderSystem.getModelViewStack();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        boolean shaderMode = ShaderDhOcclusion.isShaderPackInUse();
        Matrix4f dhMatrix = shaderMode ? ShaderDhOcclusion.lodMatrix(DhDepthHook.nearClip, DhDepthHook.farClip) : null;
        if (dhMatrix == null) dhMatrix = toMatrix(m);

        boolean depthReversed = false;
        try {
            if (latePass && earlyDepthValid) {
                depthReversed = earlyDepthReversed;
            } else {
                depthReversed = DhDepthDirection.isReversed(dhMatrix, camera, !shaderMode, !latePass);
            }
            if (!latePass) {
                earlyDepthReversed = depthReversed;
                earlyDepthValid = true;
            } else {
                earlyDepthValid = false;
            }
        } catch (Throwable ignored) {
        }

        Matrix4f viewRotation = new Matrix4f()
                .rotation(Axis.XP.rotationDegrees(camera.getXRot()))
                .rotate(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
        Matrix4f passProjection = new Matrix4f(dhMatrix).mul(new Matrix4f(viewRotation).invert());

        GlStateGuard glGuard = GlStateGuard.begin();
        Set<Integer> drawn = latePass ? new HashSet<>(rendered) : new HashSet<>();
        try {
            RenderSystem.setProjectionMatrix(passProjection, VertexSorting.DISTANCE_TO_ORIGIN);
            modelViewStack.pushPose();
            modelViewStack.setIdentity();
            RenderSystem.applyModelViewMatrix();

            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            dispatcher.setRenderShadow(false);

            if (shaderMode) ShaderDhOcclusion.begin(depthReversed);
            if (depthReversed) GL11.glDepthFunc(GL11.GL_GEQUAL);

            PoseStack pose = new PoseStack();
            pose.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
            pose.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));

            for (VehicleEntity vehicle : todo) {
                Vec3 pos = vehicle.getLegacyInterpolatedPosition(partialTick);
                pose.pushPose();
                pose.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);
                if (depthReversed) GL11.glDepthFunc(GL11.GL_GEQUAL);
                try {
                    EntityRenderer<? super VehicleEntity> renderer = dispatcher.getRenderer(vehicle);
                    renderer.render(vehicle, vehicle.getYaw(partialTick), partialTick, pose, buffers, FAR_SKY_LIGHT);
                    buffers.endBatch();
                    drawn.add(vehicle.getId());
                    FarVehicleDiagnostics.INSTANCE.visibility(vehicle, "DRAWN_DH");
                } catch (Throwable ex) {
                    LOGGER.debug("[SBW DH] Failed to render vehicle {} in DH pass", vehicle.getType(), ex);
                } finally {
                    pose.popPose();
                }
            }

            if (depthReversed) GL11.glDepthFunc(GL11.GL_LEQUAL);
            if (!loggedFirst && !drawn.isEmpty()) {
                loggedFirst = true;
                LOGGER.info("[SBW DH] Rendered {} far vehicle(s) directly into Distant Horizons buffer", drawn.size());
            }
            rendered = drawn;
        } finally {
            if (shaderMode) {
                try {
                    ShaderDhOcclusion.end();
                } catch (Throwable ignored) {
                }
            }
            dispatcher.setRenderShadow(true);
            modelViewStack.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
            glGuard.end();
        }
    }

    private static Matrix4f toMatrix(float[] m) {
        return new Matrix4f(
                m[0], m[1], m[2], m[3],
                m[4], m[5], m[6], m[7],
                m[8], m[9], m[10], m[11],
                m[12], m[13], m[14], m[15]
        );
    }
}
