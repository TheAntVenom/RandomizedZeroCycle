package com.rzc.command;

import com.rzc.config.Config;

import java.util.function.Function;

/** Everything /rzc can change, with the text that chat and tab completion show for it. */
public enum Setting {
    MODE("mode", "How the dragon's first node is picked",
        config -> config.mode + (config.mode.details(config).isEmpty() ? "" : " (" + config.mode.details(config) + ")")),
    SPAWN_HEIGHT("spawnHeight", "Height the dragon spawns at (0 to " + Config.MAX_HEIGHT + ")",
        config -> String.valueOf(config.spawnHeight)),
    Y_OFFSET("yOffset", "Raises or lowers the first node (-" + Config.MAX_Y_OFFSET + " to " + Config.MAX_Y_OFFSET + ")",
        config -> String.valueOf(config.yOffset)),
    SPAWN_MSG("spawnMsg", "Chat message with the first node when the dragon spawns",
        config -> onOff(config.spawnMsg)),
    DEATH_MSG("deathMsg", "Chat message with the run's details when the dragon dies",
        config -> onOff(config.deathMsg)),
    NODE_MARKER("nodeMarker", "Column of particles at the first node",
        config -> onOff(config.nodeMarker) + " (#" + config.nodeMarkerColor + ")");

    public final String label;
    public final String description;
    private final Function<Config, String> value;

    Setting(String label, String description, Function<Config, String> value) {
        this.label = label;
        this.description = description;
        this.value = value;
    }

    public String value(Config config) {
        return value.apply(config);
    }

    private static String onOff(boolean value) {
        return value ? "on" : "off";
    }
}
