package com.atsuishio.superbwarfare.config.client

import com.atsuishio.superbwarfare.config.buildClientConfig

object PlaneControlConfig {

    @JvmField
    val DYNAMIC_CAMERA_STRENGTH = buildClientConfig {
        push("control")
        push("plane")

        comment("Camera chase movement magnitude in first/third person; 0 disables chase, 1 gives full movement; cockpit position is unaffected")
        defineInRange("dynamic_camera_strength", 0.5, 0.0, 1.0)
            .also {
                pop()
                pop()
            }
    }

    @JvmField
    val INVERT_POINTING_PITCH = buildClientConfig {
        push("control")
        push("plane")

        comment("Invert world-direction mouse aiming; false means mouse up moves the aim marker up")
        define("invert_pointing_pitch", false)
            .also {
                pop()
                pop()
            }
    }

    @JvmField
    val JOYSTICK_SENSITIVITY = buildClientConfig {
        push("control")
        push("plane")

        comment("Fixed-wing mouse-aim multiplier; does not change camera or other vehicle sensitivity")
        defineInRange("joystick_sensitivity", 1.0, 0.1, 2.0)
            .also {
                pop()
                pop()
            }
    }
}
