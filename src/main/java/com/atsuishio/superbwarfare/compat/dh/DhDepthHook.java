package com.atsuishio.superbwarfare.compat.dh;

import com.seibel.distanthorizons.api.methods.events.DhApiEventRegister;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeRenderEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiCancelableEventParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class DhDepthHook extends DhApiBeforeRenderEvent {

    private static final Logger LOGGER = LoggerFactory.getLogger(DhDepthHook.class);

    public static volatile float nearClip = 0.0F;
    public static volatile float farClip = 0.0F;
    public static volatile boolean captured = false;
    public static volatile float[] mvmProj = null;

    private static boolean registered = false;
    private static boolean loggedFirstCapture = false;

    public static boolean register() {
        if (registered) return true;
        try {
            Object result = DhApiEventRegister.on(DhApiBeforeRenderEvent.class, new DhDepthHook());
            if (!DhDepthTexture.succeeded(result)) {
                LOGGER.warn("[SBW DH] Could not register DhApiBeforeRenderEvent yet -> {}", result);
                return false;
            }
            registered = true;
            LOGGER.info("[SBW DH] Registered DhApiBeforeRenderEvent");
            return true;
        } catch (Throwable e) {
            LOGGER.warn("[SBW DH] Failed to register DhApiBeforeRenderEvent", e);
            return false;
        }
    }

    @Override
    public void beforeRender(DhApiCancelableEventParam<DhApiRenderParam> param) {
        try {
            Object renderParam = extractRenderParam(param);
            if (renderParam == null) return;

            Float near = readFloat(renderParam, "nearClipPlane");
            Float far = readFloat(renderParam, "farClipPlane");
            if (near == null || far == null || far <= near) return;

            nearClip = near;
            farClip = far;
            captured = true;

            float[] m = readMatrix(renderParam, "dhMvmProjMatrix");
            if (m != null) mvmProj = m;

            if (!loggedFirstCapture) {
                loggedFirstCapture = true;
                LOGGER.info("[SBW DH] Captured DH projection: near={} far={}", near, far);
            }
        } catch (Throwable ignored) {
        }
    }

    private static Object extractRenderParam(Object param) throws IllegalAccessException {
        if (param == null) return null;
        for (Field f : param.getClass().getFields()) {
            Object v = f.get(param);
            if (v instanceof DhApiRenderParam) return v;
            if (v != null) {
                for (Class<?> c = v.getClass(); c != null; c = c.getSuperclass()) {
                    if (c.getSimpleName().equals("DhApiRenderParam")) return v;
                }
            }
        }
        return null;
    }

    private static Float readFloat(Object obj, String fieldName) {
        try {
            Object v = obj.getClass().getField(fieldName).get(obj);
            return v instanceof Number n ? n.floatValue() : null;
        } catch (Throwable e) {
            return null;
        }
    }

    private static float[] readMatrix(Object obj, String fieldName) {
        try {
            Object mat = obj.getClass().getField(fieldName).get(obj);
            if (mat == null) return null;
            Method getValues = mat.getClass().getMethod("getValuesAsArray");
            Object arr = getValues.invoke(mat);
            if (arr instanceof float[] fa && fa.length >= 16) return fa;
            if (arr instanceof double[] da && da.length >= 16) {
                float[] out = new float[16];
                for (int i = 0; i < 16; i++) out[i] = (float) da[i];
                return out;
            }
            return null;
        } catch (Throwable e) {
            return null;
        }
    }
}
