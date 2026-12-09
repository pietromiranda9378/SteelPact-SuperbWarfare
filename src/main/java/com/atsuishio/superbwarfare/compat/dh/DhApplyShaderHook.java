package com.atsuishio.superbwarfare.compat.dh;

import com.seibel.distanthorizons.api.methods.events.DhApiEventRegister;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeApplyShaderRenderEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiCancelableEventParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DhApplyShaderHook extends DhApiBeforeApplyShaderRenderEvent {

    private static final Logger LOGGER = LoggerFactory.getLogger(DhApplyShaderHook.class);
    private static boolean registered = false;

    public static boolean register() {
        if (registered) return true;
        try {
            Object result = DhApiEventRegister.on(DhApiBeforeApplyShaderRenderEvent.class, new DhApplyShaderHook());
            if (!DhDepthTexture.succeeded(result)) {
                LOGGER.warn("[SBW DH] Could not register DhApiBeforeApplyShaderRenderEvent -> {}", result);
                return false;
            }
            registered = true;
            LOGGER.info("[SBW DH] Registered DhApiBeforeApplyShaderRenderEvent");
            return true;
        } catch (Throwable e) {
            LOGGER.warn("[SBW DH] Failed to register DhApiBeforeApplyShaderRenderEvent", e);
            return false;
        }
    }

    @Override
    public void beforeRender(DhApiCancelableEventParam<DhApiRenderParam> event) {
        try {
            DhFarVehicleRenderer.render(false);
        } catch (Throwable ignored) {
        }
    }
}
