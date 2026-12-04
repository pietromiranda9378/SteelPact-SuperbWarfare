package com.atsuishio.superbwarfare.api.diagnostics;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class DebugFeaturePolicy {
    public static final String PLAYTEST_MARKER = "/META-INF/superbwarfare/playtest-variant.json";
    public static final String DEV_OPT_IN_PROPERTY = "bvp.debug.tools";
    private static final int MAX_MARKER_BYTES = 1024;
    private static final boolean REDUCED_ROSTER_PLAYTEST = readPlaytestMarkerPresence();
    private static final boolean ALLOWED = !REDUCED_ROSTER_PLAYTEST && Boolean.getBoolean("bvp.debug.tools");

    private DebugFeaturePolicy() {
    }

    public static boolean allowsDebugTools() {
        return ALLOWED;
    }

    public static boolean isReducedRosterPlaytest() {
        return REDUCED_ROSTER_PLAYTEST;
    }

    public static boolean isDiagnosticPropertyEnabled(String name) {
        return ALLOWED && Boolean.getBoolean(name);
    }

    private static boolean readPlaytestMarkerPresence() {
        try {
            try (InputStream stream = DebugFeaturePolicy.class.getResourceAsStream("/META-INF/superbwarfare/playtest-variant.json")) {
                if (stream == null) {
                    return false;
                }

                byte[] bytes = stream.readNBytes(1025);
                if (bytes.length > 1024) {
                    throw new IllegalArgumentException("marker exceeds 1024 bytes");
                }

                JsonObject marker = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
                if (marker.size() != 3
                    || !marker.has("schema")
                    || !marker.get("schema").isJsonPrimitive()
                    || !marker.getAsJsonPrimitive("schema").isNumber()
                    || !marker.get("schema").getAsString().equals("1")
                    || !marker.has("variant")
                    || !marker.get("variant").isJsonPrimitive()
                    || !marker.getAsJsonPrimitive("variant").isString()
                    || !marker.get("variant").getAsString().equals("reduced-roster-playtest")
                    || !marker.has("disableDebugTools")
                    || !marker.get("disableDebugTools").isJsonPrimitive()
                    || !marker.getAsJsonPrimitive("disableDebugTools").isBoolean()
                    || !marker.get("disableDebugTools").getAsBoolean()) {
                    throw new IllegalArgumentException("unsupported playtest marker");
                }

                return true;
            }
        } catch (Exception e) {
            LogUtils.getLogger().warn("Playtest marker is unreadable or invalid; debug tools are disabled", e);
            return true;
        }
    }
}
