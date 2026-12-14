package com.rzc.command;

import com.rzc.config.Config;
import com.rzc.config.Mode;

/** Descriptions for the fixed words of /rzc, which Minecraft's commands have no place for. */
public final class WordHelp {
    private WordHelp() {
    }

    /** Whether chat input is for this command, including just "/rzc" itself. */
    public static boolean isRzcCommand(String input) {
        return input.equals("/rzc") || input.startsWith("/rzc ");
    }

    /**
     * @param typed  the command up to the word being completed, such as "/rzc mode "
     * @param word   the suggested word
     * @param config the settings in use, or null if they aren't known because the server is elsewhere
     * @return the description, or null if there is none
     */
    public static String describe(String typed, String word, Config config) {
        switch (typed.trim().replaceFirst("^/", "").replaceAll(" +", " ")) {
            case "":
                return "Shows all Randomized Zero Cycle settings";
            case "rzc":
                if (word.equals("reload")) {
                    return "Reads the config file again";
                }
                for (Setting setting : Setting.values()) {
                    if (setting.label.equals(word)) {
                        return setting.description + (config == null ? "" : ": " + setting.value(config));
                    }
                }
                return null;
            case "rzc mode":
                for (Mode mode : Mode.values()) {
                    if (mode.name().equals(word)) {
                        String details = config == null ? "" : mode.details(config);
                        return mode.description + (details.isEmpty() ? "" : ": " + details);
                    }
                }
                return null;
            case "rzc spawnMsg":
            case "rzc deathMsg":
                return word.equals("on") ? "Show the message" : "Hide the message";
            case "rzc nodeMarker":
                return word.equals("on") ? "Show the marker" : word.equals("off") ? "Hide the marker" : "Change its color";
            default:
                return null;
        }
    }
}
