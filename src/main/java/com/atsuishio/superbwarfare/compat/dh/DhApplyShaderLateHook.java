package com.atsuishio.superbwarfare.compat.dh;

import com.seibel.distanthorizons.api.methods.events.DhApiEventRegister;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeApplyShaderRenderEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiCancelableEventParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DhApplyShaderLateHook extends DhApiBeforeApplyShaderRenderEvent {

    private static final Logger LOGGER = LoggerFactory.getLogger(DhApplyShaderLateHook.class);
    private static boolean registered = false;

    public static boolean register() {
        if (registered) return true;
        try {
            Object result = DhApiEventRegister.on(DhApiBeforeApplyShaderRenderEvent.class, new DhApplyShaderLateHook());
            if (!DhDepthTexture.succeeded(result)) {
                return false;
            }
            registered = true;
            LOGGER.info("[SBW DH] Registered DhApplyShaderLateHook");
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    public static boolean isRegistered() {
        return registered;
    }

    @Override
    public void beforeRender(DhApiCancelableEventParam<DhApiRenderParam> event) {
        try {
            DhFarVehicleRenderer.render(true);
        } catch (Throwable ignored) {
        }
    }
}
