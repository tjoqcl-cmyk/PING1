package net.vansen.fastserverpings.servers;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class PresetServers {
    private static final Map<String, String> PRESETS;

    static {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("hypixel", "mc.hypixel.net:25565");
        map.put("local", "127.0.0.1:25565");
        PRESETS = Collections.unmodifiableMap(map);
    }

    private PresetServers() {
    }

    public static String resolveAlias(String input) {
        if (input == null) {
            return null;
        }
        return PRESETS.getOrDefault(input.toLowerCase(), input);
    }

    public static Map<String, String> all() {
        return PRESETS;
    }
}
