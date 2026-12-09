package com.atsuishio.superbwarfare.compat.dh;

import net.minecraft.client.Camera;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.FloatBuffer;

public final class DhDepthDirection {

    private static final Logger LOGGER = LoggerFactory.getLogger(DhDepthDirection.class);
    private static final FloatBuffer RANGE = BufferUtils.createFloatBuffer(16);

    private static long lastGlQueryMs = 0L;
    private static boolean glRangeReversed = false;
    private static float glClearDepth = 1.0F;
    private static Boolean lastLogged = null;

    private DhDepthDirection() {}

    public static boolean isReversed(Matrix4f dhMatrix, Camera camera, boolean useClearValue, boolean mayQueryGl) {
        Boolean byMatrix = reversedByMatrix(dhMatrix, camera);
        if (mayQueryGl) queryGlState();

        boolean reversed = byMatrix != null ? (byMatrix ^ glRangeReversed) : glRangeReversed;
        if (useClearValue && !reversed && glClearDepth < 0.5F) reversed = true;

        if (lastLogged == null || lastLogged != reversed) {
            lastLogged = reversed;
            LOGGER.info("[SBW DH] Depth direction: {} (matrix={}, rangeRev={}, clearDepth={})",
                    reversed ? "REVERSED" : "NORMAL", byMatrix, glRangeReversed, glClearDepth);
        }
        return reversed;
    }

    private static Boolean reversedByMatrix(Matrix4f dhMatrix, Camera camera) {
        if (dhMatrix == null || camera == null) return null;
        Vector3f look = camera.getLookVector();
        float nearD = ndcZ(dhMatrix, look.x() * 32.0F, look.y() * 32.0F, look.z() * 32.0F);
        float farD = ndcZ(dhMatrix, look.x() * 512.0F, look.y() * 512.0F, look.z() * 512.0F);
        if (Float.isNaN(nearD) || Float.isNaN(farD) || Math.abs(nearD - farD) < 1.0E-5F) return null;
        return nearD > farD;
    }

    private static float ndcZ(Matrix4f m, float x, float y, float z) {
        Vector4f v = m.transform(new Vector4f(x, y, z, 1.0F));
        if (Math.abs(v.w()) < 1.0E-6F) return Float.NaN;
        return v.z() / v.w();
    }

    private static void queryGlState() {
        long now = System.currentTimeMillis();
        if (now - lastGlQueryMs < 1000L) return;
        lastGlQueryMs = now;
        try {
            RANGE.clear();
            GL11.glGetFloatv(GL11.GL_DEPTH_RANGE, RANGE);
            glRangeReversed = RANGE.get(0) > RANGE.get(1);
            glClearDepth = GL11.glGetFloat(GL11.GL_DEPTH_CLEAR_VALUE);
        } catch (Throwable ignored) {
        }
    }
}
