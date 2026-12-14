package com.rzc.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Node marker colors, stored as six hex digits without a '#'. */
public final class MarkerColor {
    public static final String DEFAULT = "FF0000";
    public static final Map<String, String> PRESETS;

    static {
        Map<String, String> presets = new LinkedHashMap<>();
        presets.put("red", "FF0000");
        presets.put("orange", "FF8000");
        presets.put("yellow", "FFFF00");
        presets.put("green", "00FF00");
        presets.put("cyan", "00FFFF");
        presets.put("blue", "0000FF");
        presets.put("magenta", "FF00FF");
        presets.put("white", "FFFFFF");
        presets.put("black", "000000");
        PRESETS = Collections.unmodifiableMap(presets);
    }

    private MarkerColor() {
    }

    /** Accepts a preset name, "RRGGBB", "#RRGGBB" or "r g b". Returns null for anything else. */
    public static String parse(String input) {
        if (input == null) {
            return null;
        }
        String text = input.trim().toLowerCase(Locale.ROOT);
        if (PRESETS.containsKey(text)) {
            return PRESETS.get(text);
        }
        if (text.matches("#?[0-9a-f]{6}")) {
            return text.replace("#", "").toUpperCase(Locale.ROOT);
        }
        if (text.matches("\\d{1,3} +\\d{1,3} +\\d{1,3}")) {
            StringBuilder hex = new StringBuilder();
            for (String part : text.split(" +")) {
                int channel = Integer.parseInt(part);
                if (channel > 255) {
                    return null;
                }
                hex.append(String.format("%02X", channel));
            }
            return hex.toString();
        }
        return null;
    }

    public static int toRgb(String hex) {
        return Integer.parseInt(hex, 16);
    }
}
