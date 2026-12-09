package com.atsuishio.superbwarfare.compat.dh;

import com.mojang.blaze3d.systems.RenderSystem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class DhDepthTexture {

    private static final Logger LOGGER = LoggerFactory.getLogger(DhDepthTexture.class);
    private static boolean initialized = false;
    private static Method getDepthTextureIdMethod;
    private static Field renderProxyField;

    private DhDepthTexture() {}

    public static void registerEventsEarly() {
        try {
            boolean depth = DhDepthHook.register();
            boolean apply = DhApplyShaderHook.register();
            if (depth && apply) {
                LOGGER.info("[SBW DH] DH events registered early");
            }
        } catch (Throwable e) {
            LOGGER.warn("[SBW DH] Early DH registration failed; will retry on first frame", e);
        }
    }

    public static void init() {
        if (initialized) return;
        initialized = true;
        try {
            DhDepthHook.register();
            DhApplyShaderHook.register();
            DhApplyShaderLateHook.register();

            Class<?> delayed = Class.forName("com.seibel.distanthorizons.api.DhApi$Delayed");
            renderProxyField = delayed.getField("renderProxy");
            Object proxy = renderProxyField.get(null);
            if (proxy != null) {
                getDepthTextureIdMethod = proxy.getClass().getMethod("getDhDepthTextureId");
            }
            LOGGER.info("[SBW DH] DH integration ready (Thread={})", RenderSystem.isOnRenderThread());
        } catch (Throwable e) {
            LOGGER.warn("[SBW DH] DH integration init failed", e);
        }
    }

    static boolean succeeded(Object result) {
        if (result == null) return true;
        try {
            Object success = result.getClass().getField("success").get(result);
            return !(success instanceof Boolean b) || b;
        } catch (Throwable e) {
            return true;
        }
    }

    static int fetchDepthTextureId() {
        try {
            if (renderProxyField == null) return -1;
            Object proxy = renderProxyField.get(null);
            if (proxy == null) return -1;
            if (getDepthTextureIdMethod == null) {
                getDepthTextureIdMethod = proxy.getClass().getMethod("getDhDepthTextureId");
            }
            Object result = getDepthTextureIdMethod.invoke(proxy);
            if (result == null) return -1;
            Object success = result.getClass().getField("success").get(result);
            if (success instanceof Boolean b && !b) return -1;
            Object payload = result.getClass().getField("payload").get(result);
            return payload instanceof Number n ? n.intValue() : -1;
        } catch (Throwable e) {
            return -1;
        }
    }
}
